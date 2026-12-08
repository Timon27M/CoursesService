package com.example.CoursesService.exceptions;

import java.util.UUID;

public class SubmissionNotFoundException extends NotFoundException {
    public SubmissionNotFoundException(UUID id) {
        super("Решение с id=" + id + " не найдено");
    }

    public SubmissionNotFoundException(String message) {
        super(message);
    }
}