package com.encodev.reservaswavu.shared.security;

import com.encodev.reservaswavu.usuario.Usuario;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Date;

@Component
public class JwtService {

    // En un proyecto real, esta clave debe venir de una variable de entorno,
    // NUNCA hardcodeada en el código ni subida a un repositorio público.
    private final SecretKey secretKey = Keys.hmacShaKeyFor(
            "cambia-esta-clave-por-una-larga-y-secreta-de-al-menos-32-caracteres".getBytes()
    );

    private static final long EXPIRATION_MS = 1000 * 60 * 60 * 8; // 8 horas

    public String generarToken(Usuario usuario) {
        return Jwts.builder()
                .subject(usuario.getEmail())
                .claim("rol", usuario.getRol().name())
                .claim("businessId", usuario.getBusiness() != null ? usuario.getBusiness().getId() : null)
                .claim("professionalId", usuario.getProfessional() != null ? usuario.getProfessional().getId() : null)
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + EXPIRATION_MS))
                .signWith(secretKey)
                .compact();
    }

    public String extraerEmail(String token) {
        return parseClaims(token).getSubject();
    }

    public boolean esTokenValido(String token) {
        try {
            parseClaims(token);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    private io.jsonwebtoken.Claims parseClaims(String token) {
        return Jwts.parser()
                .verifyWith(secretKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}