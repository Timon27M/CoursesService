package com.example.CoursesService.services;

import com.example.CoursesService.entities.User;
import com.example.CoursesService.exceptions.UserAlreadyConfirmedException;
import com.example.CoursesService.exceptions.UserNotFoundException;
import com.example.CoursesService.repositoreis.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository userRepository;

    public User createUser(String email, String passwordHash) {
        try {
            return userRepository.saveAndFlush(new User(email, passwordHash));
        } catch (DataIntegrityViolationException e) {
            throw new UserAlreadyConfirmedException(email);
        }
    }

    public User getUserByEmail(String email) {
        return userRepository.findByEmail(email).orElseThrow(() -> new UserNotFoundException(email));
    }

    public User getCurrentUserById() {
        UUID userId = UUID.fromString(SecurityContextHolder.getContext().getAuthentication().getName());
        return userRepository.findByUserId(userId).orElseThrow(() -> new UserNotFoundException(userId.toString()));
    }

    public User getUserById(UUID userId) {
        return userRepository.findByUserId(userId)
                .orElseThrow(() -> new UserNotFoundException(userId.toString()));
    }

    public void ensureEmailNotTaken(String email) {
        if (userRepository.existsByEmail(email)) {
            throw new UserAlreadyConfirmedException(email);
        }
    }

    public void ensureEmailTaken(String email) {
        if (!userRepository.existsByEmail(email)) {
            throw new UserNotFoundException(email);
        }
    }
}
