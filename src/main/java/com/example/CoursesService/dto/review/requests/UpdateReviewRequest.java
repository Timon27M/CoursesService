package com.example.CoursesService.dto.review.requests;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;

public record UpdateReviewRequest(
        @Min(value = 1, message = "rating должен быть от 1 до 5")
        @Max(value = 5, message = "rating должен быть от 1 до 5")
        Integer rating,

        @Size(max = 2000, message = "comment не должен превышать 2000 символов")
        String comment
) {}