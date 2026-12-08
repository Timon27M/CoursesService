package com.example.CoursesService.exceptions;

public class UserNotFoundException extends RuntimeException {
    public UserNotFoundException(String field) {
        super("User with полем " + field + " is already exists");
    }
}
