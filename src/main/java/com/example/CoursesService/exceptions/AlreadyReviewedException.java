package com.example.CoursesService.exceptions;

import java.util.UUID;

public class AlreadyReviewedException extends DuplicateEntityException {
    public AlreadyReviewedException(UUID courseId, UUID studentId) {
        super("Студент id=" + studentId + " уже оставил отзыв на курс id=" + courseId
                + ". Один студент — один отзыв на курс.");
    }
}