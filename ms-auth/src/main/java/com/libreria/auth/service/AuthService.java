package com.libreria.auth.service;

import com.libreria.auth.dto.AuthResponse;
import com.libreria.auth.dto.LoginRequest;
import com.libreria.auth.dto.RegisterRequest;

public interface AuthService {
    AuthResponse authenticateUser(LoginRequest loginRequest);
    AuthResponse registerUser(RegisterRequest registerRequest);
    boolean validateToken(String token);
}