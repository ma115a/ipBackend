package net.etfbl.Project.security;

import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.util.Date;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import net.etfbl.Project.model.Role;

@Component
public class JwtUtil {

    private static final long EXPIRATION_TIME = 1000L * 60 * 60 * 24;

    private final Key signingKey;

    public JwtUtil(@Value("${jwt.secret}") String secret) {
        byte[] bytes = secret.getBytes(StandardCharsets.UTF_8);
        if (bytes.length < 32) {
            throw new IllegalStateException("jwt.secret must be at least 32 bytes long");
        }
        this.signingKey = Keys.hmacShaKeyFor(bytes);
    }

    public String genereteToken(String email, String role, Long entityId) {
        return Jwts.builder().setSubject(email).claim("role", role).claim("entityId", entityId)
                .setIssuedAt(new Date(System.currentTimeMillis()))
                .setExpiration(new Date(System.currentTimeMillis() + EXPIRATION_TIME))
                .signWith(signingKey, SignatureAlgorithm.HS256).compact();
    }

    /**
     * Validates the token and returns the caller, or null if the token is invalid or expired.
     */
    public AuthUser parse(String token) {
        try {
            Claims claims = Jwts.parserBuilder().setSigningKey(signingKey).build().parseClaimsJws(token).getBody();
            Role role = Role.valueOf(claims.get("role", String.class));
            Long entityId = claims.get("entityId", Long.class);
            return new AuthUser(claims.getSubject(), role, entityId);
        } catch (JwtException | IllegalArgumentException e) {
            return null;
        }
    }
}
