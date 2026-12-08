package com.example.CoursesService.exceptions;

import java.util.UUID;

public class QuizNotFoundException extends NotFoundException {
    public QuizNotFoundException(UUID id) {
        super("Тест с id=" + id + " не найден");
    }

    public QuizNotFoundException(String message) {
        super(message);
    }
}