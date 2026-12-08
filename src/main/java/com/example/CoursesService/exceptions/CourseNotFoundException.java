package com.example.CoursesService.exceptions;

import java.util.UUID;

public class CourseNotFoundException extends NotFoundException {
    public CourseNotFoundException(UUID id) {
        super("Курс с id=" + id + " не найден");
    }
}