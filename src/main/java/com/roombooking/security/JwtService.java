package com.roombooking.security;

import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.function.Function;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import com.roombooking.model.User;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;

@Service
public class JwtService {

    @Value("${app.jwt.secret}")
    private String secret;

    @Value("${app.jwt.expiration-ms}")
    private long expirationMs;

    private SecretKey key;

    @PostConstruct
    void validateConfiguration() {
        if (!StringUtils.hasText(secret)) {
            throw new IllegalStateException("JWT_SECRET is missing. Add it to the .env file or environment.");
        }
        if (expirationMs <= 0) {
            throw new IllegalStateException("JWT_EXPIRATION_MS must be greater than zero.");
        }

        byte[] decodedKey = decodeSecret(secret);
        if (decodedKey.length < 32) {
            throw new IllegalStateException(
                    "JWT_SECRET is too short: it must be at least 32 bytes (Base64 of 32 random bytes, or a 32+ character string).");
        }
        this.key = Keys.hmacShaKeyFor(decodedKey);
    }

    // Accepts standard Base64, URL-safe Base64 (uses '-' and '_'), or a plain text secret.
    private static byte[] decodeSecret(String raw) {
        String value = raw.trim();
        try {
            return Decoders.BASE64.decode(value);
        } catch (RuntimeException ignored) {
            // not standard Base64
        }
        try {
            return Decoders.BASE64URL.decode(value);
        } catch (RuntimeException ignored) {
            // not URL-safe Base64 either
        }
        return value.getBytes(StandardCharsets.UTF_8);
    }

    public String generateToken(User user) {
        Date now = new Date();
        return Jwts.builder()
                .subject(user.getEmail())
                .claim("role", user.getRole().name())
                .issuedAt(now)
                .expiration(new Date(now.getTime() + expirationMs))
                .signWith(key)
                .compact();
    }

    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    public boolean isTokenValid(String token, UserDetails userDetails) {
        return extractUsername(token).equals(userDetails.getUsername())
                && extractClaim(token, Claims::getExpiration).after(new Date())
                && userDetails.isEnabled();
    }

    private <T> T extractClaim(String token, Function<Claims, T> resolver) {
        Claims claims = Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload();
        return resolver.apply(claims);
    }
}
