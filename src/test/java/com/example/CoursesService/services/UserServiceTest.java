package com.example.CoursesService.services;

import com.example.CoursesService.entities.User;
import com.example.CoursesService.exceptions.UserAlreadyConfirmedException;
import com.example.CoursesService.exceptions.UserNotFoundException;
import com.example.CoursesService.repositoreis.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    private String email;
    User u;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserService userService;

    @BeforeEach
    void setUp() {
        u = new User("test@test.com", "password1234");
        email = "test@test.com";
    }

    @Test
    void createUser_savesAndReturnsUser() {
        when(userRepository.saveAndFlush(any(User.class))).thenReturn(u);
        assertEquals(u, userService.createUser("test@test.com", "hash1234"));
    }

    @Test
    void createUser_UserAlreadyExists_throwsException() {

        when(userRepository.saveAndFlush(any(User.class))).thenThrow(new UserAlreadyConfirmedException("test@test.com"));

        assertThrows(UserAlreadyConfirmedException.class, () -> userService.createUser("test@test.com", "hash1234"));
    }

    @Test
    void getUser_successReturnsUser() {

        when(userRepository.findByEmail(eq(email))).thenReturn(Optional.of(u));

        assertEquals(u, userService.getUserByEmail(email));
    }

    @Test
    void getUser_UserNotFound_throwsException() {

        when(userRepository.findByEmail(eq(email))).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class, () -> userService.getUserByEmail(email));
    }

    @Test
    void ensureEmailNotTaken_throwsException() {
        when(userRepository.existsByEmail(eq(email))).thenReturn(true);

        assertThrows(UserAlreadyConfirmedException.class, () -> userService.ensureEmailNotTaken(email));
    }

    @Test
    void ensureEmailExists_throwsException() {
        when(userRepository.existsByEmail(eq(email))).thenReturn(false);

        assertThrows(UserNotFoundException.class, () -> userService.ensureEmailTaken(email));
    }
}