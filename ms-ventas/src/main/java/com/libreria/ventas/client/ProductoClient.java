package com.libreria.ventas.client;

import com.libreria.ventas.dto.ProductoDTO;
import com.libreria.ventas.fallback.ProductoFallback;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "ms-producto", fallback = ProductoFallback.class)
public interface ProductoClient {

    @GetMapping("/api/productos/{id}")
    ProductoDTO getProductoById(@PathVariable("id") Long id);

    @GetMapping("/api/productos/{id}/validate-stock")
    boolean validateStock(@PathVariable("id") Long id, @RequestParam("cantidad") Integer cantidad);

    @PutMapping("/api/productos/{id}/stock")
    void updateStock(@PathVariable("id") Long id, @RequestParam("cantidad") Integer cantidad);
}