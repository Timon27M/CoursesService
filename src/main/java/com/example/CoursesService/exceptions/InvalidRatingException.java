package com.example.CoursesService.exceptions;

public class InvalidRatingException extends InvalidOperationException {
    public InvalidRatingException(int rating) {
        super("Оценка должна быть в диапазоне 1..5, получено: " + rating);
    }
}