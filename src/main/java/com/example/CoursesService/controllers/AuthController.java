package com.example.CoursesService.controllers;

import com.example.CoursesService.dto.authDto.authorization.AuthorizationRequestDto;
import com.example.CoursesService.dto.authDto.authorization.AuthorizationResponseDto;
import com.example.CoursesService.services.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {
    private final AuthService authService;

    @PostMapping("/register")
    public AuthorizationResponseDto register(@Valid @RequestBody AuthorizationRequestDto requestDto) {
        return new AuthorizationResponseDto(authService.register(requestDto));
    }

    @PostMapping("/login")
    public AuthorizationResponseDto login(@Valid @RequestBody AuthorizationRequestDto requestDto) {
        return new AuthorizationResponseDto(authService.login(requestDto));
    }

}
