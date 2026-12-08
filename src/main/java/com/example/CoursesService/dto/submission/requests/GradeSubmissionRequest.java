package com.example.CoursesService.dto.submission.requests;

import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

public record GradeSubmissionRequest(
        @PositiveOrZero(message = "score должен быть неотрицательным")
        Integer score,

        @Size(max = 5000, message = "feedback не должен превышать 5000 символов")
        String feedback
) {}