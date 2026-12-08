package com.example.CoursesService.dto.quiz.responses;

import com.example.CoursesService.entities.Quiz;

import java.time.LocalDateTime;
import java.util.UUID;

public record QuizResponse(
        UUID id,
        UUID moduleId,
        String title,
        Integer timeLimit,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public static QuizResponse from(Quiz quiz) {
        return new QuizResponse(
                quiz.getId(),
                quiz.getModule().getId(),
                quiz.getTitle(),
                quiz.getTimeLimit(),
                quiz.getCreatedAt(),
                quiz.getUpdatedAt()
        );
    }
}