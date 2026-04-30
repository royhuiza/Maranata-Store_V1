package com.libreria.ventas.fallback;

import com.libreria.ventas.client.ProductoClient;
import com.libreria.ventas.dto.ProductoDTO;
import org.springframework.stereotype.Component;

@Component
public class ProductoFallback implements ProductoClient {
    
    @Override
    public ProductoDTO getProductoById(Long id) {
        ProductoDTO producto = new ProductoDTO();
        producto.setId(id);
        producto.setNombre("Producto no disponible");
        producto.setPrecio(null);
        return producto;
    }
    
    @Override
    public boolean validateStock(Long id, Integer cantidad) {
        return false;
    }
    
    @Override
    public void updateStock(Long id, Integer cantidad) {
        // Fallback: no hacer nada
    }
}