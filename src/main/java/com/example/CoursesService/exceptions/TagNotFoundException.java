package com.example.CoursesService.exceptions;

import java.util.UUID;

public class TagNotFoundException extends NotFoundException {
    public TagNotFoundException(UUID id) {
        super("Тег с id=" + id + " не найден");
    }

    public TagNotFoundException(String name) {
        super("Тег с названием '" + name + "' не найден");
    }
}