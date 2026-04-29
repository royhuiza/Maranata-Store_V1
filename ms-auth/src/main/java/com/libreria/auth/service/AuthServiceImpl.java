package com.libreria.auth.service;

import com.libreria.auth.dto.AuthResponse;
import com.libreria.auth.dto.LoginRequest;
import com.libreria.auth.dto.RegisterRequest;
import com.libreria.auth.model.Rol;
import com.libreria.auth.model.Usuario;
import com.libreria.auth.repository.RolRepository;
import com.libreria.auth.repository.UsuarioRepository;
import com.libreria.auth.security.JwtService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class AuthServiceImpl implements AuthService {

    private final UsuarioRepository  usuarioRepo;
    private final RolRepository      rolRepo;
    private final JwtService         jwtService;
    private final PasswordEncoder    passwordEncoder;
    private final AuthenticationManager authManager;

    @Override
    public AuthResponse login(LoginRequest request) {
        log.info("🔐 Intentando login para: {}", request.getEmail());

        authManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getEmail(),
                        request.getPassword()
                )
        );

        Usuario usuario = usuarioRepo
                .findByEmail(request.getEmail())
                .orElseThrow(() ->
                        new RuntimeException("Usuario no encontrado"));

        String token = jwtService.generarToken(usuario);

        log.info("✅ Login exitoso para: {}", usuario.getEmail());

        return AuthResponse.builder()
                .token(token)
                .tipo("Bearer")
                .email(usuario.getEmail())
                .nombre(usuario.getNombre() + " " + usuario.getApellido())
                .rol(usuario.getRol().getNombre())
                .expiracionMs(jwtService.getExpiration())
                .build();
    }

    @Override
    public AuthResponse register(RegisterRequest request) {
        log.info("📝 Registrando usuario: {}", request.getEmail());

        if (usuarioRepo.existsByEmail(request.getEmail())) {
            throw new RuntimeException(
                    "El email ya está registrado: " + request.getEmail()
            );
        }

        Rol rol = rolRepo.findByNombre(request.getRol().toUpperCase())
                .orElseThrow(() -> new RuntimeException(
                        "Rol no encontrado: " + request.getRol()
                ));

        Usuario usuario = Usuario.builder()
                .nombre(request.getNombre())
                .apellido(request.getApellido())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .rol(rol)
                .activo(true)
                .build();

        usuarioRepo.save(usuario);

        String token = jwtService.generarToken(usuario);

        log.info("✅ Usuario registrado exitosamente: {}", usuario.getEmail());

        return AuthResponse.builder()
                .token(token)
                .tipo("Bearer")
                .email(usuario.getEmail())
                .nombre(usuario.getNombre() + " " + usuario.getApellido())
                .rol(rol.getNombre())
                .expiracionMs(jwtService.getExpiration())
                .build();
    }
}