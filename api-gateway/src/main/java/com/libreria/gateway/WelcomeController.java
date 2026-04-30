package com.libreria.gateway;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.HashMap;
import java.util.Map;

@RestController
public class WelcomeController {

    @GetMapping("/")
    public Map<String, Object> welcome() {
        Map<String, Object> response = new HashMap<>();
        response.put("message", "Bienvenido a Maranata-Store API Gateway");
        response.put("endpoints", Map.of(
                "Usuarios", "POST /api/auth/register, GET /api/auth/usuarios",
                "Clientes", "GET /api/clientes, POST /api/clientes",
                "Productos", "GET /api/productos, POST /api/productos",
                "Ventas", "GET /api/ventas, POST /api/ventas",
                "Eureka Dashboard", "http://localhost:8761"
        ));
        return response;
    }

    @GetMapping("/health")
    public Map<String, String> health() {
        return Map.of("status", "UP", "service", "API Gateway");
    }
}