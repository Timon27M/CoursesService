package com.example.CoursesService.services;

import com.example.CoursesService.dto.authDto.authorization.AuthorizationRequestDto;
import com.example.CoursesService.entities.User;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final UserService userService;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public String register(AuthorizationRequestDto requestDto) {
        userService.ensureEmailNotTaken(requestDto.email());

        String passwordHash = passwordEncoder.encode(requestDto.password());

        User user = userService.createUser(requestDto.email(), passwordHash);

        return jwtService.generateToken(user);
    }

    public String login(AuthorizationRequestDto requestDto) {
        userService.ensureEmailTaken(requestDto.email());

        User user = userService.getUserByEmail(requestDto.email());

        if (!passwordEncoder.matches(requestDto.password(), user.getPasswordHash())) {
            throw new IllegalArgumentException("Неверный пароль");
        }

        return jwtService.generateToken(user);
    }
}
