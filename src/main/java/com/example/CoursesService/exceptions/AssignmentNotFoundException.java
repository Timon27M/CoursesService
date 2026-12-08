package com.example.CoursesService.exceptions;

import java.util.UUID;

public class AssignmentNotFoundException extends NotFoundException {
    public AssignmentNotFoundException(UUID id) {
        super("Задание с id=" + id + " не найдено");
    }
}