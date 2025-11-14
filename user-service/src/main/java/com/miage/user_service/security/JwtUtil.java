package com.miage.user_service.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

@Component
@Slf4j
public class JwtUtil {
    
    private final SecretKey SECRET_KEY = Keys.hmacShaKeyFor(
        "mySecretKeyForJWTTokenGenerationThatIsLongEnough12345678".getBytes()
    );
    private final long EXPIRATION_TIME = 86400000; // 24 heures
    
    public String generateToken(String username, String role) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("role", role);
        return createToken(claims, username);
    }
    
    private String createToken(Map<String, Object> claims, String subject) {
        return Jwts.builder()
                .claims(claims)
                .subject(subject)
                .issuedAt(new Date(System.currentTimeMillis()))
                .expiration(new Date(System.currentTimeMillis() + EXPIRATION_TIME))
                .signWith(SECRET_KEY)
                .compact();
    }
    
    public String extractUsername(String token) {
        try {
            return extractClaims(token).getSubject();
        } catch (JwtException e) {
            log.error("Erreur lors de l'extraction du username: {}", e.getMessage());
            return null;
        }
    }
    
    public String extractRole(String token) {
        try {
            return extractClaims(token).get("role", String.class);
        } catch (JwtException e) {
            log.error("Erreur lors de l'extraction du role: {}", e.getMessage());
            return null;
        }
    }
    
    public Date extractExpiration(String token) {
        try {
            return extractClaims(token).getExpiration();
        } catch (JwtException e) {
            log.error("Erreur lors de l'extraction de l'expiration: {}", e.getMessage());
            return null;
        }
    }
    
    private Claims extractClaims(String token) {
        return Jwts.parser()
                .verifyWith(SECRET_KEY)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
    
    public Boolean isTokenExpired(String token) {
        try {
            Date expiration = extractExpiration(token);
            return expiration != null && expiration.before(new Date());
        } catch (Exception e) {
            return true;
        }
    }
    
    public Boolean validateToken(String token, String username) {
        try {
            final String tokenUsername = extractUsername(token);
            return tokenUsername != null 
                   && tokenUsername.equals(username) 
                   && !isTokenExpired(token);
        } catch (Exception e) {
            log.error("Token validation failed: {}", e.getMessage());
            return false;
        }
    }
}