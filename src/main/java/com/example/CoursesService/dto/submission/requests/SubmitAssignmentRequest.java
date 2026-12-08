package com.example.CoursesService.dto.submission.requests;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record SubmitAssignmentRequest(
        @NotBlank(message = "Поле content обязательно")
        @Size(max = 20000, message = "content не должен превышать 20000 символов")
        String content
) {}