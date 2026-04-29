package com.libreria.auth.dto;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuthResponse {
    private String token;
    private String tipo;
    private String email;
    private String nombre;
    private String rol;
    private Long   expiracionMs;
}