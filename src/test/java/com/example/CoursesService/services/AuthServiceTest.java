package com.example.CoursesService.services;

import com.example.CoursesService.dto.authDto.authorization.AuthorizationRequestDto;
import com.example.CoursesService.entities.User;
import com.example.CoursesService.exceptions.UserAlreadyConfirmedException;
import com.example.CoursesService.exceptions.UserNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {
    private String email = "test@test.com";
    private String password = "password1234";
    private String token = "TOKEN1234";
    private User u = new User(email, password);

    private AuthorizationRequestDto requsetDto = new AuthorizationRequestDto(email, password);

    @Mock
    private UserService userService;

    @Mock
    private JwtService jwtService;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private AuthService authService;

    @Test
    void register_successReturnToken() {
        String passwordHash = "passwordHash";
        doNothing().when(userService).ensureEmailNotTaken(eq(email));
        when(passwordEncoder.encode(password)).thenReturn(passwordHash);
        when(userService.createUser(email, passwordHash)).thenReturn(u);
        when(jwtService.generateToken(u)).thenReturn(token);

        assertEquals(token, authService.register(requsetDto));
    }

    @Test
    void register_failReturnTokenUserConfirmed_throwsException() {
        String passwordHash = "passwordHash";
        doNothing().when(userService).ensureEmailNotTaken(eq(email));
        when(passwordEncoder.encode(password)).thenReturn(passwordHash);
        when(userService.createUser(email, passwordHash)).thenThrow(new UserAlreadyConfirmedException(""));

        assertThrows(UserAlreadyConfirmedException.class, () -> authService.register(requsetDto));
    }

    @Test
    void register_ensureEmailNotTakenFailed_throwsException() {
        doThrow(new UserAlreadyConfirmedException("")).when(userService).ensureEmailNotTaken(eq(email));

        assertThrows(UserAlreadyConfirmedException.class, () -> authService.register(requsetDto));
    }

    @Test
    void login_successReturnToken() {
        doNothing().when(userService).ensureEmailTaken(eq(email));
        when(userService.getUser(email)).thenReturn(u);
        when(passwordEncoder.matches(password, u.getPasswordHash())).thenReturn(true);
        when(jwtService.generateToken(u)).thenReturn(token);

        assertEquals(token, authService.login(requsetDto));
    }

    @Test
    void login_failReturnTokenUserNotFound_throwsException() {
        doNothing().when(userService).ensureEmailTaken(eq(email));
        when(userService.getUser(email)).thenThrow(new UserNotFoundException(""));

        assertThrows(UserNotFoundException.class, () -> authService.login(requsetDto));
    }

    @Test
    void login_ensureEmailTakenFailed_throwsException() {
        doThrow(new UserNotFoundException("")).when(userService).ensureEmailTaken(eq(email));
        assertThrows(UserNotFoundException.class, () -> authService.login(requsetDto));
    }
}