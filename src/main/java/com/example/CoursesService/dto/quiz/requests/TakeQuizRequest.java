package com.example.CoursesService.dto.quiz.requests;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;
import java.util.Map;
import java.util.UUID;

public record TakeQuizRequest(
        @NotNull(message = "Поле answers обязательно")
        @NotEmpty(message = "answers не должен быть пустым")
        Map<UUID, List<UUID>> answers
) {}