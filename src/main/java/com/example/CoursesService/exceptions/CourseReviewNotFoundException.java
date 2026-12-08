package com.example.CoursesService.exceptions;

import java.util.UUID;

public class CourseReviewNotFoundException extends NotFoundException {
    public CourseReviewNotFoundException(UUID id) {
        super("Отзыв с id=" + id + " не найден");
    }

    public CourseReviewNotFoundException(String message) {
        super(message);
    }
}