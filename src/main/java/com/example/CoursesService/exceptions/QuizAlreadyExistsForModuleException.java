package com.example.CoursesService.exceptions;

import java.util.UUID;

public class QuizAlreadyExistsForModuleException extends DuplicateEntityException {
    public QuizAlreadyExistsForModuleException(UUID moduleId) {
        super("Для модуля id=" + moduleId + " уже создан тест (один модуль — один тест).");
    }
}