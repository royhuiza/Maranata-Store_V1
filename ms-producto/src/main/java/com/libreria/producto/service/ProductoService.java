package com.libreria.producto.service;

import com.libreria.producto.dto.ProductoRequest;
import com.libreria.producto.dto.ProductoResponse;

import java.math.BigDecimal;
import java.util.List;

public interface ProductoService {
    ProductoResponse createProducto(ProductoRequest request);
    ProductoResponse updateProducto(Long id, ProductoRequest request);
    ProductoResponse getProductoById(Long id);
    ProductoResponse getProductoByCodigo(String codigo);
    List<ProductoResponse> getAllProductos();
    List<ProductoResponse> getActiveProductos();
    List<ProductoResponse> searchProductos(String nombre);
    List<ProductoResponse> getProductosByCategoria(Long categoriaId);
    List<ProductoResponse> getProductosByPriceRange(BigDecimal min, BigDecimal max);
    List<ProductoResponse> getLowStockProducts(Integer threshold);
    void deleteProducto(Long id);
    void updateStock(Long id, Integer cantidad);
    boolean validateStock(Long id, Integer cantidadRequerida);
}