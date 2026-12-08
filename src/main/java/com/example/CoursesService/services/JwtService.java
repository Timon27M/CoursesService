package com.example.CoursesService.services;

import com.example.CoursesService.entities.User;
import com.example.CoursesService.properties.JwtProperties;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.MalformedJwtException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class JwtService {
    private final SecretKey jwtSecretKey;
    private final JwtProperties jwtProperties;

    public String generateToken(User user) {
        return Jwts.builder()
                .subject(user.getUserId().toString())
                .claim("role", user.getUserRole().name())
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + jwtProperties.expirationTime().toMillis()))
                .signWith(jwtSecretKey)
                .compact();
    }

    public UUID extractUserID(String token) {
        String subject =
                Jwts.parser()
                        .verifyWith(jwtSecretKey)
                        .build()
                        .parseSignedClaims(token)
                        .getPayload()
                        .getSubject();

        return UUID.fromString(subject);
    }

    public String extractUserRole(String token) {
         Claims claims = Jwts.parser()
                .verifyWith(jwtSecretKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();

        return claims.get("role", String.class);
    }

    public boolean isTokenValid(String token) {
        try {
            Jwts.parser().verifyWith(jwtSecretKey).build().parseSignedClaims(token);
            return true;
        } catch (MalformedJwtException e) {
            return false;
        }
    }

    public boolean isTokenExpired(String token) {
        try {
            Claims claims =
                    Jwts.parser().verifyWith(jwtSecretKey).build().parseSignedClaims(token).getPayload();

            return claims.getExpiration().before(new Date());
        } catch (Exception e) {
            return true;
        }
    }
}
