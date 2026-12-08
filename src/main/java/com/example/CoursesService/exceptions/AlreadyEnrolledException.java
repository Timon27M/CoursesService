package com.example.CoursesService.exceptions;

import java.util.UUID;

public class AlreadyEnrolledException extends DuplicateEntityException {
    public AlreadyEnrolledException(UUID courseId, UUID userId) {
        super("Пользователь id=" + userId + " уже записан на курс id=" + courseId);
    }
}