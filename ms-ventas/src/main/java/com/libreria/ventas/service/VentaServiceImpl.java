package com.libreria.ventas.service;

import com.libreria.ventas.client.ClienteClient;
import com.libreria.ventas.client.ProductoClient;
import com.libreria.ventas.dto.*;
import com.libreria.ventas.model.Venta;
import com.libreria.ventas.model.VentaDetalle;
import com.libreria.ventas.repository.VentaDetalleRepository;
import com.libreria.ventas.repository.VentaRepository;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class VentaServiceImpl implements VentaService {

    private static final String VENTAS_SERVICE = "ventasService";

    @Autowired
    private VentaRepository ventaRepository;

    @Autowired
    private VentaDetalleRepository ventaDetalleRepository;

    @Autowired
    private ProductoClient productoClient;

    @Autowired
    private ClienteClient clienteClient;

    @Override
    @Transactional
    @CircuitBreaker(name = VENTAS_SERVICE, fallbackMethod = "createVentaFallback")
    @Retry(name = VENTAS_SERVICE)
    public VentaResponse createVenta(VentaRequest request) {
        // Validar cliente
        ClienteDTO cliente = clienteClient.getClienteById(request.getClienteId());
        if (cliente == null || cliente.getId() == null) {
            throw new RuntimeException("Cliente no encontrado con ID: " + request.getClienteId());
        }

        // Crear venta
        Venta venta = new Venta();
        venta.setCodigoVenta(generateCodigoVenta());
        venta.setClienteId(request.getClienteId());
        venta.setMetodoPago(request.getMetodoPago());
        venta.setObservaciones(request.getObservaciones());
        venta.setEstado("COMPLETADA");

        List<VentaDetalle> detalles = request.getDetalles().stream().map(detalleRequest -> {
            // Validar producto y stock
            ProductoDTO producto = productoClient.getProductoById(detalleRequest.getProductoId());
            if (producto == null || producto.getId() == null) {
                throw new RuntimeException("Producto no encontrado con ID: " + detalleRequest.getProductoId());
            }

            boolean stockValid = productoClient.validateStock(detalleRequest.getProductoId(),
                    detalleRequest.getCantidad());
            if (!stockValid) {
                throw new RuntimeException("Stock insuficiente para el producto: " + producto.getNombre() +
                        ". Stock actual: " + producto.getStock());
            }

            // Actualizar stock
            productoClient.updateStock(detalleRequest.getProductoId(), -detalleRequest.getCantidad());

            VentaDetalle detalle = new VentaDetalle();
            detalle.setProductoId(detalleRequest.getProductoId());
            detalle.setCantidad(detalleRequest.getCantidad());
            detalle.setPrecioUnitario(producto.getPrecio());
            detalle.setSubtotal(producto.getPrecio().multiply(BigDecimal.valueOf(detalleRequest.getCantidad())));
            detalle.setVenta(venta);

            return detalle;
        }).collect(Collectors.toList());

        BigDecimal subtotal = detalles.stream()
                .map(VentaDetalle::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        venta.setSubtotal(subtotal);
        BigDecimal iva = subtotal.multiply(BigDecimal.valueOf(0.19));
        venta.setIva(iva);
        venta.setTotal(subtotal.add(iva));
        venta.setDetalles(detalles);

        Venta savedVenta = ventaRepository.save(venta);
        return convertToResponse(savedVenta, cliente);
    }

    @Override
    public VentaResponse getVentaById(Long id) {
        Venta venta = ventaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Venta no encontrada con ID: " + id));
        ClienteDTO cliente = clienteClient.getClienteById(venta.getClienteId());
        return convertToResponse(venta, cliente);
    }

    @Override
    public VentaResponse getVentaByCodigo(String codigo) {
        Venta venta = ventaRepository.findByCodigoVenta(codigo)
                .orElseThrow(() -> new RuntimeException("Venta no encontrada con código: " + codigo));
        ClienteDTO cliente = clienteClient.getClienteById(venta.getClienteId());
        return convertToResponse(venta, cliente);
    }

    @Override
    public List<VentaResponse> getAllVentas() {
        return ventaRepository.findAll().stream()
                .map(venta -> {
                    ClienteDTO cliente = clienteClient.getClienteById(venta.getClienteId());
                    return convertToResponse(venta, cliente);
                })
                .collect(Collectors.toList());
    }

    @Override
    public List<VentaResponse> getVentasByCliente(Long clienteId) {
        return ventaRepository.findByClienteId(clienteId).stream()
                .map(venta -> {
                    ClienteDTO cliente = clienteClient.getClienteById(venta.getClienteId());
                    return convertToResponse(venta, cliente);
                })
                .collect(Collectors.toList());
    }

    @Override
    public List<VentaResponse> getVentasByDateRange(LocalDateTime start, LocalDateTime end) {
        return ventaRepository.findByFechaVentaBetween(start, end).stream()
                .map(venta -> {
                    ClienteDTO cliente = clienteClient.getClienteById(venta.getClienteId());
                    return convertToResponse(venta, cliente);
                })
                .collect(Collectors.toList());
    }

    @Override
    public List<VentaResponse> getVentasByEstado(String estado) {
        return ventaRepository.findByEstado(estado).stream()
                .map(venta -> {
                    ClienteDTO cliente = clienteClient.getClienteById(venta.getClienteId());
                    return convertToResponse(venta, cliente);
                })
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    @CircuitBreaker(name = VENTAS_SERVICE, fallbackMethod = "cancelVentaFallback")
    public void cancelVenta(Long id) {
        Venta venta = ventaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Venta no encontrada con ID: " + id));

        if ("CANCELADA".equals(venta.getEstado())) {
            throw new RuntimeException("La venta ya está cancelada");
        }

        // Revertir stock
        List<VentaDetalle> detalles = ventaDetalleRepository.findByVentaId(id);
        detalles.forEach(detalle -> {
            productoClient.updateStock(detalle.getProductoId(), detalle.getCantidad());
        });

        venta.setEstado("CANCELADA");
        ventaRepository.save(venta);
    }

    @Override
    public List<VentaResponse> getVentasWithFilters(Long clienteId, String estado, LocalDateTime startDate,
            LocalDateTime endDate) {
        List<Venta> ventas = ventaRepository.findAll();

        if (clienteId != null) {
            ventas = ventas.stream()
                    .filter(v -> v.getClienteId().equals(clienteId))
                    .collect(Collectors.toList());
        }

        if (estado != null && !estado.isEmpty()) {
            ventas = ventas.stream()
                    .filter(v -> v.getEstado().equals(estado))
                    .collect(Collectors.toList());
        }

        if (startDate != null && endDate != null) {
            ventas = ventas.stream()
                    .filter(v -> !v.getFechaVenta().isBefore(startDate) && !v.getFechaVenta().isAfter(endDate))
                    .collect(Collectors.toList());
        }

        return ventas.stream()
                .map(venta -> {
                    ClienteDTO cliente = clienteClient.getClienteById(venta.getClienteId());
                    return convertToResponse(venta, cliente);
                })
                .collect(Collectors.toList());
    }

    // Métodos Fallback para Resilience4j
    public VentaResponse createVentaFallback(VentaRequest request, Exception e) {
        VentaResponse fallbackResponse = new VentaResponse();
        fallbackResponse.setCodigoVenta("ERROR-" + System.currentTimeMillis());
        fallbackResponse.setTotal(BigDecimal.ZERO);
        fallbackResponse.setEstado("ERROR");
        fallbackResponse.setObservaciones("Error al procesar la venta: " + e.getMessage());
        return fallbackResponse;
    }

    public void cancelVentaFallback(Long id, Exception e) {
        throw new RuntimeException(
                "Error al cancelar la venta. El servicio no está disponible temporalmente: " + e.getMessage());
    }

    private String generateCodigoVenta() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
        return "VENTA-" + LocalDateTime.now().format(formatter);
    }

    private VentaResponse convertToResponse(Venta venta, ClienteDTO cliente) {
        VentaResponse response = new VentaResponse();
        response.setId(venta.getId());
        response.setCodigoVenta(venta.getCodigoVenta());
        response.setClienteId(venta.getClienteId());
        response.setClienteNombre(
                cliente != null ? cliente.getNombre() + " " + cliente.getApellido() : "Cliente no disponible");
        response.setFechaVenta(venta.getFechaVenta());
        response.setSubtotal(venta.getSubtotal());
        response.setIva(venta.getIva());
        response.setTotal(venta.getTotal());
        response.setEstado(venta.getEstado());
        response.setMetodoPago(venta.getMetodoPago());
        response.setObservaciones(venta.getObservaciones());

        List<VentaDetalleResponse> detallesResponse = venta.getDetalles().stream()
                .map(detalle -> {
                    VentaDetalleResponse detalleResponse = new VentaDetalleResponse();
                    detalleResponse.setId(detalle.getId());
                    detalleResponse.setProductoId(detalle.getProductoId());
                    detalleResponse.setCantidad(detalle.getCantidad());
                    detalleResponse.setPrecioUnitario(detalle.getPrecioUnitario());
                    detalleResponse.setSubtotal(detalle.getSubtotal());

                    try {
                        ProductoDTO producto = productoClient.getProductoById(detalle.getProductoId());
                        if (producto != null) {
                            detalleResponse.setProductoNombre(producto.getNombre());
                            detalleResponse.setProductoCodigo(producto.getCodigo());
                        }
                    } catch (Exception e) {
                        detalleResponse.setProductoNombre("Producto no disponible");
                        detalleResponse.setProductoCodigo("N/A");
                    }
                    return detalleResponse;
                })
                .collect(Collectors.toList());

        response.setDetalles(detallesResponse);
        return response;
    }
}