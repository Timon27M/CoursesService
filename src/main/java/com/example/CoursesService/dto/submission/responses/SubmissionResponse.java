package com.example.CoursesService.dto.submission.responses;

import com.example.CoursesService.entities.Submission;

import java.time.LocalDateTime;
import java.util.UUID;

public record SubmissionResponse(
        UUID id,
        UUID assignmentId,
        String assignmentTitle,
        UUID studentId,
        String studentEmail,
        String content,
        Integer score,
        String feedback,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public static SubmissionResponse from(Submission submission) {
        return new SubmissionResponse(
                submission.getId(),
                submission.getAssignment().getId(),
                submission.getAssignment().getTitle(),
                submission.getStudent().getUserId(),
                submission.getStudent().getEmail(),
                submission.getContent(),
                submission.getScore(),
                submission.getFeedback(),
                submission.getCreatedAt(),
                submission.getUpdatedAt()
        );
    }
}