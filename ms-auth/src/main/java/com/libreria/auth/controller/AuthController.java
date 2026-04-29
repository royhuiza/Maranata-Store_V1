package com.libreria.auth.controller;

import com.libreria.auth.dto.AuthResponse;
import com.libreria.auth.dto.LoginRequest;
import com.libreria.auth.dto.RegisterRequest;
import com.libreria.auth.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(
            @Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(
            @Valid @RequestBody RegisterRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(authService.register(request));
    }

    @GetMapping("/validate")
    public ResponseEntity<Map<String, String>> validate() {
        return ResponseEntity.ok(
                Map.of("status", "OK", "mensaje", "Token válido ✓")
        );
    }
}