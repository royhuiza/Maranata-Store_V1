package com.libreria.gateway.filter;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.security.Key;
import java.util.List;

@Slf4j
@Component
public class JwtAuthFilter implements GlobalFilter, Ordered {

    @Value("${application.security.jwt.secret-key}")
    private String secretKey;

    private static final List<String> RUTAS_PUBLICAS = List.of(
            "/api/auth/login",
            "/api/auth/register",
            "/api/auth/refresh",
            "/actuator"
    );

    @Override
    public Mono<Void> filter(ServerWebExchange exchange,
                             GatewayFilterChain chain) {

        String path = exchange.getRequest().getURI().getPath();

        // Permitir rutas públicas sin token
        boolean esPublica = RUTAS_PUBLICAS.stream()
                .anyMatch(path::startsWith);

        if (esPublica) {
            log.info("✅ Ruta pública: {}", path);
            return chain.filter(exchange);
        }

        // Verificar header Authorization
        String authHeader = exchange.getRequest()
                .getHeaders()
                .getFirst(HttpHeaders.AUTHORIZATION);

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            log.warn("❌ Token no proporcionado para ruta: {}", path);
            return respuestaNoAutorizada(exchange, "Token no proporcionado");
        }

        try {
            String token = authHeader.substring(7);

            Claims claims = Jwts.parserBuilder()
                    .setSigningKey(getSigningKey())
                    .build()
                    .parseClaimsJws(token)
                    .getBody();

            log.info("✅ Token válido para usuario: {}", claims.getSubject());

            // Propagar info del usuario a los microservicios downstream
            ServerHttpRequest requestMutado = exchange.getRequest()
                    .mutate()
                    .header("X-User-Email", claims.getSubject())
                    .header("X-User-Roles",
                            claims.get("roles", List.class) != null
                                    ? claims.get("roles", List.class).toString()
                                    : "")
                    .build();

            return chain.filter(
                    exchange.mutate().request(requestMutado).build()
            );

        } catch (ExpiredJwtException e) {
            log.error("❌ Token expirado: {}", e.getMessage());
            return respuestaNoAutorizada(exchange, "Token expirado");
        } catch (JwtException e) {
            log.error("❌ Token inválido: {}", e.getMessage());
            return respuestaNoAutorizada(exchange, "Token inválido");
        }
    }

    private Mono<Void> respuestaNoAutorizada(ServerWebExchange exchange,
                                             String mensaje) {
        exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
        exchange.getResponse().getHeaders()
                .setContentType(MediaType.APPLICATION_JSON);
        byte[] body = ("{\"error\":\"" + mensaje + "\",\"status\":401}").getBytes();
        var buffer = exchange.getResponse().bufferFactory().wrap(body);
        return exchange.getResponse().writeWith(Mono.just(buffer));
    }

    private Key getSigningKey() {
        byte[] keyBytes = Decoders.BASE64.decode(secretKey);
        return Keys.hmacShaKeyFor(keyBytes);
    }

    @Override
    public int getOrder() {
        return -1;
    }
}