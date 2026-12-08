package com.example.CoursesService.exceptions;

import java.util.UUID;

public class ModuleNotFoundException extends NotFoundException {
    public ModuleNotFoundException(UUID id) {
        super("Модуль с id=" + id + " не найден");
    }
}
