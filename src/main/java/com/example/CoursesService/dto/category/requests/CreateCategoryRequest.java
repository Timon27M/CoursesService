package com.example.CoursesService.dto.category.requests;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateCategoryRequest(
        @NotBlank(message = "Поле name обязательно")
        @Size(max = 100, message = "name не должен превышать 100 символов")
        String name
) {}