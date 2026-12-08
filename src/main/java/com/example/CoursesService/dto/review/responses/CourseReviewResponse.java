package com.example.CoursesService.dto.review.responses;

import com.example.CoursesService.entities.CourseReview;

import java.time.LocalDateTime;
import java.util.UUID;

public record CourseReviewResponse(
        UUID id,
        UUID courseId,
        String courseTitle,
        UUID studentId,
        String studentEmail,
        Integer rating,
        String comment,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public static CourseReviewResponse from(CourseReview review) {
        return new CourseReviewResponse(
                review.getId(),
                review.getCourse().getId(),
                review.getCourse().getTitle(),
                review.getStudent().getUserId(),
                review.getStudent().getEmail(),
                review.getRating(),
                review.getComment(),
                review.getCreatedAt(),
                review.getUpdatedAt()
        );
    }
}