package com.libreria.ventas.service;

import com.libreria.ventas.client.*;
import com.libreria.ventas.dto.*;
import com.libreria.ventas.model.*;
import com.libreria.ventas.repository.*;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class VentaServiceImpl implements VentaService {

    private final VentaRepository ventaRepo;
    private final DetalleVentaRepository detalleRepo;
    private final ProductoClient productoClient;
    private final ClienteClient clienteClient;

    private static final AtomicInteger correlativo = new AtomicInteger(1);

    @Override
    @CircuitBreaker(name = "producto-cb", fallbackMethod = "fallbackCrearVenta")
    public VentaResponseDTO crear(VentaDTO dto) {
        log.info("🛒 Iniciando proceso para crear venta...");

        // 1. Validar cliente (sin Circuit Breaker en este ejemplo para simplificar)
        ClienteClienteDTO cliente = clienteClient.obtenerPorId(dto.getClienteId());
        if (cliente == null || !cliente.getActivo()) {
            throw new RuntimeException("Cliente no válido o no disponible.");
        }

        String numeroVenta = "V-" + String.format("%08d", correlativo.getAndIncrement());
        Venta venta = Venta.builder()
                .numeroVenta(numeroVenta)
                .clienteId(dto.getClienteId())
                .estado(EstadoVenta.PENDIENTE)
                .build();

        List<DetalleVenta> detalles = new ArrayList<>();
        BigDecimal subtotalTotal = BigDecimal.ZERO;

        // 2. Procesar cada detalle (AQUÍ APLICA EL CIRCUIT BREAKER)
        for (DetalleVentaDTO d : dto.getDetalles()) {
            // Llamada al microservicio de productos
            ProductoClienteDTO producto = productoClient.obtenerPorId(d.getProductoId());

            if (!producto.getActivo()) {
                throw new RuntimeException("Producto no está activo: " + producto.getCodigo());
            }
            if (producto.getStock() < d.getCantidad()) {
                throw new RuntimeException("Stock insuficiente para: " + producto.getCodigo());
            }

            BigDecimal precioUnit = producto.getPrecioVenta();
            BigDecimal subtotal = precioUnit.multiply(BigDecimal.valueOf(d.getCantidad()));
            subtotalTotal = subtotalTotal.add(subtotal);

            detalles.add(DetalleVenta.builder()
                    .productoId(d.getProductoId())
                    .nombreProducto(producto.getNombre())
                    .cantidad(d.getCantidad())
                    .precioUnitario(precioUnit)
                    .subtotal(subtotal)
                    .build());
        }

        // 3. Calcular totales y guardar
        BigDecimal igv = subtotalTotal.multiply(new BigDecimal("0.18"));
        BigDecimal total = subtotalTotal.add(igv);
        venta.setSubtotal(subtotalTotal);
        venta.setIgv(igv);
        venta.setTotal(total);
        venta.setEstado(EstadoVenta.CONFIRMADA);

        Venta guardada = ventaRepo.save(venta);
        detalles.forEach(d -> d.setVenta(guardada));
        detalleRepo.saveAll(detalles);

        // 4. Actualizar stock (otra llamada que podría fallar)
        detalles.forEach(d -> productoClient.actualizarStock(d.getProductoId(), -d.getCantidad()));

        log.info("✅ Venta creada exitosamente: {}", guardada.getNumeroVenta());
        return toDTO(guardada, detalles);
    }

    // MÉTODO DE FALLBACK
    public VentaResponseDTO fallbackCrearVenta(VentaDTO dto, Throwable t) {
        log.error("⚡ FALLBACK ACTIVADO: No se pudo crear la venta. Causa: {}", t.getMessage());
        // Aquí puedes, por ejemplo, guardar la venta en un estado 'PENDIENTE_REVISION'
        // o simplemente notificar el error. Por ahora, lanzamos una excepción.
        throw new RuntimeException("Servicio no disponible, por favor intente más tarde. " + t.getMessage());
    }

    // ... (resto de los métodos toDTO, obtenerPorId, etc.)
}