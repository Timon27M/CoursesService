package com.example.CoursesService.exceptions;

public class UserAlreadyConfirmedException extends RuntimeException {
    public UserAlreadyConfirmedException(String email) {
        super("User with email " + email + " is already exists");
    }
}
