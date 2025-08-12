package com.bookclub.security;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import javax.crypto.SecretKey;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;

@Service
public class JwtService {

    @Value("${jwt.secret}") private String secret;
    @Value("${jwt.issuer:bookclub}") private String issuer;
    @Value("${jwt.ttl-minutes:60}") private long ttlMinutes;

    private SecretKey key;

    @PostConstruct
    void init() {
        // HS256 key must be >= 256 bits. Keep secret at least 32 chars.
        this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    public String issueToken(Long memberId, String email, String role) {
        Instant now = Instant.now();
        return Jwts.builder()
                .setSubject(String.valueOf(memberId))
                .setIssuer(issuer)
                .setIssuedAt(Date.from(now))
                .setExpiration(Date.from(now.plus(Duration.ofMinutes(ttlMinutes))))
                .claim("email", email)
                .claim("role", role)
                .signWith(key, SignatureAlgorithm.HS256)
                .compact();
    }

    public Jws<Claims> parse(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(key)
                .requireIssuer(issuer)
                .build()
                .parseClaimsJws(token);
    }

    public boolean isValid(String token) {
        try { parse(token); return true; }
        catch (JwtException | IllegalArgumentException e) { return false; }
    }

    public Long memberId(String token) {
        return Long.valueOf(parse(token).getBody().getSubject());
    }

    public String email(String token) {
        return parse(token).getBody().get("email", String.class);
    }

    public String role(String token) {
        return parse(token).getBody().get("role", String.class);
    }
}
