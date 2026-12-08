package com.example.CoursesService.exceptions;

public class InvalidQuizAnswerException extends InvalidOperationException {
    public InvalidQuizAnswerException(String message) {
        super(message);
    }
}