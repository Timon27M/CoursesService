package com.example.CoursesService.services;

import com.example.CoursesService.entities.User;
import com.example.CoursesService.properties.JwtProperties;
import io.jsonwebtoken.Jwts;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;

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
}
