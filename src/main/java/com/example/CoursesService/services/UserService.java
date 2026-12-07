package com.example.CoursesService.services;

import com.example.CoursesService.entities.User;
import com.example.CoursesService.exceptions.UserAlreadyConfirmedException;
import com.example.CoursesService.exceptions.UserNotFoundException;
import com.example.CoursesService.repositoreis.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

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

    public User getUser(String email) {
        return userRepository.findByEmail(email).orElseThrow(() -> new UserNotFoundException(email));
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
