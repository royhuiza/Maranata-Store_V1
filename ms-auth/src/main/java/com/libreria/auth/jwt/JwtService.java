package com.libreria.auth.jwt;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;

@Service
public class JwtService {

    private final String SECRET = "MaranataStoreClaveSuperSeguraJWT2026Maranata"; // Clave secreta para firmar el JWT
    private final SecretKey key = Keys.hmacShaKeyFor(SECRET.getBytes()); // Generar la clave secreta para firmar el JWT

    // Generación de un JWT con el nombre de usuario
    public String generateToken(String username) {
        long expirationTime = 86400000; // El token expirará en 1 día (86400000 ms)

        return Jwts.builder()
                .setSubject(username)  // El "subject" del JWT será el nombre de usuario
                .setIssuedAt(new Date())  // Fecha de emisión
                .setExpiration(new Date(System.currentTimeMillis() + expirationTime)) // Fecha de expiración
                .signWith(key, SignatureAlgorithm.HS256)  // Firmado con HMAC y SHA-256
                .compact();  // Construye y retorna el token JWT
    }

    // Validación de un JWT
    public Claims validateToken(String token) throws ExpiredJwtException, UnsupportedJwtException, MalformedJwtException {
        try {
            return Jwts.parserBuilder()
                    .setSigningKey(key)  // Validar el token con la misma clave secreta
                    .build()
                    .parseClaimsJws(token)
                    .getBody();  // Retorna los "claims" (información) del token
        } catch (Exception e) {
            throw new ExpiredJwtException(null, null, "Token expirado o inválido.");
        }
    }

    // Extraer el nombre de usuario del JWT
    public String extractUsername(String token) {
        return validateToken(token).getSubject();
    }
}