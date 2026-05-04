package com.libreria.ventas.client;

import com.libreria.ventas.dto.ClienteDTO;
import io.github.resilience4j.bulkhead.annotation.Bulkhead;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.ratelimiter.annotation.RateLimiter;
import io.github.resilience4j.retry.annotation.Retry;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Component
public class ClienteClient {

    private final RestTemplate restTemplate;

    public ClienteClient(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    @CircuitBreaker(name = "clienteService", fallbackMethod = "fallbackCliente")
    @Retry(name = "clienteService")
    @RateLimiter(name = "clienteService")
    @Bulkhead(name = "clienteService")
    public ClienteDTO obtenerCliente(Long clienteId) {
        return restTemplate.getForObject(
                "http://MS-CLIENTE/clientes/" + clienteId,
                ClienteDTO.class
        );
    }

    public ClienteDTO fallbackCliente(Long clienteId, Throwable ex) {
        return ClienteDTO.fallback(clienteId);
    }
}