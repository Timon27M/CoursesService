package com.example.CoursesService.dto.assignment.responses;

import com.example.CoursesService.entities.Assignment;

import java.time.LocalDateTime;
import java.util.UUID;

public record AssignmentResponse(
        UUID id,
        UUID lessonId,
        String title,
        String description,
        LocalDateTime dueDate,
        Integer maxScore,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public static AssignmentResponse from(Assignment assignment) {
        return new AssignmentResponse(
                assignment.getId(),
                assignment.getLesson().getId(),
                assignment.getTitle(),
                assignment.getDescription(),
                assignment.getDueDate(),
                assignment.getMaxScore(),
                assignment.getCreatedAt(),
                assignment.getUpdatedAt()
        );
    }
}