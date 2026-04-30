package com.libreria.ventas.service;

import com.libreria.ventas.model.Venta;
import com.libreria.ventas.model.VentaDetalle;
import com.libreria.ventas.repository.VentaRepository;
import com.libreria.ventas.repository.VentaDetalleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.util.List;

@Service
public class VentaServiceImpl implements VentaService {

    @Autowired
    private VentaRepository ventaRepository;

    @Autowired
    private VentaDetalleRepository ventaDetalleRepository;

    @Override
    public List<Venta> listarVentas() {
        return ventaRepository.findAll();
    }

    @Override
    public Venta obtenerVenta(Long id) {
        return ventaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Venta no encontrada"));
    }

    @Override
    @Transactional
    public Venta crearVenta(Venta venta) {
        BigDecimal total = BigDecimal.ZERO;
        for (VentaDetalle detalle : venta.getDetalles()) {
            BigDecimal subtotal = detalle.getPrecioUnitario()
                    .multiply(BigDecimal.valueOf(detalle.getCantidad()));
            detalle.setSubtotal(subtotal);
            total = total.add(subtotal);
        }
        venta.setTotal(total);
        Venta savedVenta = ventaRepository.save(venta);

        for (VentaDetalle detalle : venta.getDetalles()) {
            detalle.setVentaId(savedVenta.getId());
            ventaDetalleRepository.save(detalle);
        }

        return savedVenta;
    }

    @Override
    public void eliminarVenta(Long id) {
        ventaRepository.deleteById(id);
    }
}