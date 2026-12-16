package com.earringboutique.service;

import com.earringboutique.model.CustomerUser;
import com.earringboutique.model.Role;
import com.earringboutique.repository.RevokedTokenRepository;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.time.Instant;
import java.util.Date;
import java.util.UUID;

@Service
public class JwtService {
    private final String secret;
    private final long expirationMinutes;
    private final RevokedTokenRepository revokedTokenRepository;

    public JwtService(
            @Value("${app.jwt.secret}") String secret,
            @Value("${app.jwt.expiration-minutes:60}") long expirationMinutes,
            RevokedTokenRepository revokedTokenRepository) {
        this.secret = secret;
        this.expirationMinutes = expirationMinutes;
        this.revokedTokenRepository = revokedTokenRepository;
    }

    public String generateToken(CustomerUser user) {
        Instant now = Instant.now();
        Instant expiry = now.plusSeconds(expirationMinutes * 60);
        return Jwts.builder()
                .setSubject(user.getEmail())
                .claim("uid", user.getId())
                .claim("role", user.getRole().name())
                .setId(UUID.randomUUID().toString())
                .setIssuedAt(Date.from(now))
                .setExpiration(Date.from(expiry))
                .signWith(getKey(), SignatureAlgorithm.HS256)
                .compact();
    }

    public Claims parseClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(getKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    public boolean isValid(String token) {
        try {
            Claims claims = parseClaims(token);
            String jti = claims.getId();
            return jti != null && !revokedTokenRepository.existsByJti(jti)
                    && claims.getExpiration().after(new Date());
        } catch (Exception exception) {
            return false;
        }
    }

    public void revoke(String token) {
        try {
            Claims claims = parseClaims(token);
            revokedTokenRepository.save(
                    new com.earringboutique.model.RevokedToken(
                            claims.getId(), claims.getExpiration().toInstant()));
        } catch (Exception ignored) {
        }
    }

    public String getEmail(String token) {
        return parseClaims(token).getSubject();
    }

    public Role getRole(String token) {
        return Role.valueOf(parseClaims(token).get("role", String.class));
    }

    public Long getUserId(String token) {
        return parseClaims(token).get("uid", Number.class).longValue();
    }

    public long getExpirationMinutes() {
        return expirationMinutes;
    }

    private Key getKey() {
        byte[] bytes = secret.getBytes(StandardCharsets.UTF_8);
        if (bytes.length < 32) {
            throw new IllegalStateException("JWT secret must contain at least 32 bytes");
        }
        return Keys.hmacShaKeyFor(bytes);
    }
}
