package com.example.CoursesService.exceptions;

import java.util.UUID;

public class EnrollmentNotFoundException extends NotFoundException {
    public EnrollmentNotFoundException(UUID id) {
        super("Запись на курс с id=" + id + " не найдена");
    }

    public EnrollmentNotFoundException(UUID courseId, UUID userId) {
        super("Пользователь id=" + userId + " не записан на курс id=" + courseId);
    }
}