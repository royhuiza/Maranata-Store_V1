package com.libreria.ventas.client;

import com.libreria.ventas.dto.ClienteDTO;
import com.libreria.ventas.fallback.ClienteFallback;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "ms-cliente", fallback = ClienteFallback.class)
public interface ClienteClient {

    @GetMapping("/api/clientes/{id}")
    ClienteDTO getClienteById(@PathVariable("id") Long id);
}