package com.example.CoursesService.dto.quiz.responses;

import com.example.CoursesService.entities.QuizSubmission;

import java.time.LocalDateTime;
import java.util.UUID;

public record QuizSubmissionResponse(
        UUID id,
        UUID quizId,
        String quizTitle,
        UUID studentId,
        String studentEmail,
        Integer score,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public static QuizSubmissionResponse from(QuizSubmission submission) {
        return new QuizSubmissionResponse(
                submission.getId(),
                submission.getQuiz().getId(),
                submission.getQuiz().getTitle(),
                submission.getStudent().getUserId(),
                submission.getStudent().getEmail(),
                submission.getScore(),
                submission.getCreatedAt(),
                submission.getUpdatedAt()
        );
    }
}