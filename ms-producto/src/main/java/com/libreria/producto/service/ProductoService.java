package com.libreria.producto.service;

import com.libreria.producto.model.Producto;
import java.util.List;

public interface ProductoService {

    List<Producto> listar(); // 👈 IMPORTANTE (no listarProductos)

    Producto obtenerProducto(Long id);

    Producto crearProducto(Producto producto);

    Producto actualizarProducto(Long id, Producto producto);

    void eliminarProducto(Long id);
}