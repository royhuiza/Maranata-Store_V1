package com.libreria.auth.controller;

import com.libreria.auth.dto.LoginRequest;
import com.libreria.auth.dto.AuthResponse;
import com.libreria.auth.dto.UsuarioDTO;
import com.libreria.auth.model.Usuario;
import com.libreria.auth.service.AuthService;
import com.libreria.auth.jwt.JwtService;
import com.libreria.auth.service.UsuarioDetailsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    private JwtService jwtService;

    @Autowired
    private AuthService authService;

    @Autowired
    private AuthenticationManager authenticationManager; // Spring Security's AuthenticationManager

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
        // Intenta autenticar las credenciales usando AuthenticationManager de Spring Security
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword())
        );

        // Si las credenciales son válidas, genera el JWT
        String token = jwtService.generateToken(authentication.getName());

        return ResponseEntity.ok(new AuthResponse(token));
    }

    @PostMapping("/register")
    public ResponseEntity<Usuario> register(@RequestBody UsuarioDTO usuarioDTO) {
        return ResponseEntity.ok(authService.registrarUsuario(usuarioDTO));
    }

    @GetMapping("/usuarios")
    public ResponseEntity<List<Usuario>> listarUsuarios() {
        List<Usuario> usuarios = authService.listarUsuarios(); // Obtener usuarios del servicio
        return ResponseEntity.ok(usuarios); // Retornar lista de usuarios con el código HTTP 200
    }

    @GetMapping("/usuarios/{id}")
    public ResponseEntity<Usuario> obtenerUsuario(@PathVariable Long id) {
        return ResponseEntity.ok(authService.obtenerUsuario(id));
    }

    @PutMapping("/usuarios/{id}")
    public ResponseEntity<Usuario> actualizarUsuario(@PathVariable Long id,
                                                     @RequestBody UsuarioDTO usuarioDTO) {
        return ResponseEntity.ok(authService.actualizarUsuario(id, usuarioDTO));
    }

    @DeleteMapping("/usuarios/{id}")
    public ResponseEntity<Void> eliminarUsuario(@PathVariable Long id) {
        authService.eliminarUsuario(id);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/test")
    public ResponseEntity<String> test() {
        return ResponseEntity.ok("El servicio está funcionando");
    }
}