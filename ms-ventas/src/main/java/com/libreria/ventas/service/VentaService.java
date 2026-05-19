package com.libreria.ventas.service;

import com.libreria.ventas.model.Venta;
import java.util.List;

public interface VentaService {

    List<Venta> listarVentas();

    Venta obtenerVenta(Long id);

    Venta crearVenta(Venta venta);

    void eliminarVenta(Long id);
}