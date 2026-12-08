package com.example.CoursesService.exceptions;

import java.util.UUID;

public class QuestionNotFoundException extends NotFoundException {
    public QuestionNotFoundException(UUID id) {
        super("Вопрос с id=" + id + " не найден");
    }
}