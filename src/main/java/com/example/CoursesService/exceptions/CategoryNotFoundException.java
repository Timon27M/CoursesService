package com.example.CoursesService.exceptions;

import java.util.UUID;

public class CategoryNotFoundException extends NotFoundException {
    public CategoryNotFoundException(UUID id) {
        super("Категория с id=" + id + " не найдена");
    }

    public CategoryNotFoundException(String name) {
        super("Категория с названием '" + name + "' не найдена");
    }
}