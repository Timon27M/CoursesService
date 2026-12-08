package com.example.CoursesService.dto.quiz.requests;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateAnswerOptionRequest(
        @NotBlank(message = "Поле text обязательно")
        @Size(max = 1000, message = "text не должен превышать 1000 символов")
        String text,

        boolean isCorrect
) {}