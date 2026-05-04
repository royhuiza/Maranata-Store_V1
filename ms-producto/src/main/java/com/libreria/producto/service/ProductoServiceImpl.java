package com.libreria.producto.service;

import com.libreria.producto.model.Producto;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class ProductoServiceImpl implements ProductoService {

    private List<Producto> lista = new ArrayList<>();

    @Override
    public List<Producto> listar() {
        return lista;
    }

    @Override
    public Producto obtenerProducto(Long id) {
        return lista.stream()
                .filter(p -> p.getId().equals(id))
                .findFirst()
                .orElse(null);
    }

    @Override
    public Producto crearProducto(Producto producto) {
        lista.add(producto);
        return producto;
    }

    @Override
    public Producto actualizarProducto(Long id, Producto producto) {
        Producto p = obtenerProducto(id);
        if (p != null) {
            p.setNombre(producto.getNombre());
            p.setPrecio(producto.getPrecio());
            p.setStock(producto.getStock());
        }
        return p;
    }

    @Override
    public void eliminarProducto(Long id) {
        lista.removeIf(p -> p.getId().equals(id));
    }
}