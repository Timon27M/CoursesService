package com.example.CoursesService.dto.tag.requests;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateTagRequest(
        @NotBlank(message = "Поле name обязательно")
        @Size(max = 50, message = "name не должен превышать 50 символов")
        String name
) {}