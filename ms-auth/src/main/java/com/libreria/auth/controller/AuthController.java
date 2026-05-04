package com.libreria.auth.controller;

import com.libreria.auth.dto.UsuarioDTO;
import com.libreria.auth.dto.LoginRequest;
import com.libreria.auth.dto.AuthResponse;

import com.libreria.auth.model.Usuario;

import com.libreria.auth.service.AuthService;
import com.libreria.auth.jwt.JwtService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    private JwtService jwtService;

    @Autowired
    private AuthService authService;

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request){

        if(request.getUsername().equals("admin")
                && request.getPassword().equals("123456")) {

            String token = jwtService.generateToken(request.getUsername());

            return ResponseEntity.ok(new AuthResponse(token));
        }

        return ResponseEntity.status(401).body("Credenciales inválidas");
    }

    @PostMapping("/register")
    public ResponseEntity<Usuario> register(@RequestBody UsuarioDTO usuarioDTO) {
        return ResponseEntity.ok(authService.registrarUsuario(usuarioDTO));
    }

    @GetMapping("/usuarios")
    public ResponseEntity<List<Usuario>> listarUsuarios() {
        return ResponseEntity.ok(authService.listarUsuarios());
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