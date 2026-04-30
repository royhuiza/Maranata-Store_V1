package com.libreria.producto.controller;

import com.libreria.producto.dto.ProductoRequest;
import com.libreria.producto.dto.ProductoResponse;
import com.libreria.producto.service.ProductoService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/productos")
public class ProductoController {

    @Autowired
    private ProductoService productoService;

    @PostMapping
    public ResponseEntity<ProductoResponse> createProducto(@Valid @RequestBody ProductoRequest request) {
        ProductoResponse response = productoService.createProducto(request);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProductoResponse> updateProducto(@PathVariable Long id, 
                                                            @Valid @RequestBody ProductoRequest request) {
        ProductoResponse response = productoService.updateProducto(id, request);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProductoResponse> getProductoById(@PathVariable Long id) {
        ProductoResponse response = productoService.getProductoById(id);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/codigo/{codigo}")
    public ResponseEntity<ProductoResponse> getProductoByCodigo(@PathVariable String codigo) {
        ProductoResponse response = productoService.getProductoByCodigo(codigo);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<List<ProductoResponse>> getAllProductos() {
        List<ProductoResponse> productos = productoService.getAllProductos();
        return ResponseEntity.ok(productos);
    }

    @GetMapping("/active")
    public ResponseEntity<List<ProductoResponse>> getActiveProductos() {
        List<ProductoResponse> productos = productoService.getActiveProductos();
        return ResponseEntity.ok(productos);
    }

    @GetMapping("/search")
    public ResponseEntity<List<ProductoResponse>> searchProductos(@RequestParam String nombre) {
        List<ProductoResponse> productos = productoService.searchProductos(nombre);
        return ResponseEntity.ok(productos);
    }

    @GetMapping("/categoria/{categoriaId}")
    public ResponseEntity<List<ProductoResponse>> getProductosByCategoria(@PathVariable Long categoriaId) {
        List<ProductoResponse> productos = productoService.getProductosByCategoria(categoriaId);
        return ResponseEntity.ok(productos);
    }

    @GetMapping("/price-range")
    public ResponseEntity<List<ProductoResponse>> getProductosByPriceRange(
            @RequestParam BigDecimal min, 
            @RequestParam BigDecimal max) {
        List<ProductoResponse> productos = productoService.getProductosByPriceRange(min, max);
        return ResponseEntity.ok(productos);
    }

    @GetMapping("/low-stock")
    public ResponseEntity<List<ProductoResponse>> getLowStockProducts(@RequestParam(defaultValue = "10") Integer threshold) {
        List<ProductoResponse> productos = productoService.getLowStockProducts(threshold);
        return ResponseEntity.ok(productos);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProducto(@PathVariable Long id) {
        productoService.deleteProducto(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/stock")
    public ResponseEntity<Void> updateStock(@PathVariable Long id, @RequestParam Integer cantidad) {
        productoService.updateStock(id, cantidad);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/{id}/validate-stock")
    public ResponseEntity<Boolean> validateStock(@PathVariable Long id, @RequestParam Integer cantidad) {
        boolean isValid = productoService.validateStock(id, cantidad);
        return ResponseEntity.ok(isValid);
    }
}