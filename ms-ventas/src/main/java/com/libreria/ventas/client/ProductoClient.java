package com.libreria.ventas.client;

import com.libreria.ventas.dto.ProductoDTO;
import io.github.resilience4j.bulkhead.annotation.Bulkhead;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.ratelimiter.annotation.RateLimiter;
import io.github.resilience4j.retry.annotation.Retry;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Component
public class ProductoClient {

    private final RestTemplate restTemplate;

    public ProductoClient(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    @CircuitBreaker(name = "productoService", fallbackMethod = "fallbackProducto")
    @Retry(name = "productoService")
    @RateLimiter(name = "productoService")
    @Bulkhead(name = "productoService")
    public ProductoDTO obtenerProducto(Long productoId) {
        return restTemplate.getForObject(
                "http://MS-PRODUCTO/productos/" + productoId,
                ProductoDTO.class
        );
    }

    public ProductoDTO fallbackProducto(Long productoId, Throwable ex) {
        return ProductoDTO.fallback(productoId);
    }
}
