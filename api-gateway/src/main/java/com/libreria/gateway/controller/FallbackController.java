package com.libreria.gateway.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/fallback")
public class FallbackController {

    @GetMapping("/productos")
    public ResponseEntity<?> productos() {
        return ResponseEntity.ok(
                Map.of("mensaje",
                        "Servicio de productos temporalmente no disponible")
        );
    }

    @GetMapping("/clientes")
    public ResponseEntity<?> clientes() {
        return ResponseEntity.ok(
                Map.of("mensaje",
                        "Servicio de clientes temporalmente no disponible")
        );
    }

    @GetMapping("/ventas")
    public ResponseEntity<?> ventas() {
        return ResponseEntity.ok(
                Map.of("mensaje",
                        "Servicio de ventas temporalmente no disponible")
        );
    }
}