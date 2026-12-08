package com.example.CoursesService.exceptions;

import java.util.UUID;

public class AlreadySubmittedException extends DuplicateEntityException {
    public AlreadySubmittedException(UUID assignmentId, UUID studentId) {
        super("Студент id=" + studentId + " уже отправил решение по заданию id=" + assignmentId
                + ". Повторная сдача не разрешена.");
    }
}