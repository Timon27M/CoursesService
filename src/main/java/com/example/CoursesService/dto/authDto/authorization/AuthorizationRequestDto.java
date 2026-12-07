package com.example.CoursesService.dto.authDto.authorization;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record AuthorizationRequestDto (
    @Email(message = "Некорректный формат email")
    @NotBlank(message = "Поле email обязательно")
    String email,

    @NotNull(message = "Поле password обязательно")
    @Size(min = 8, max = 100, message = "Пароль должен быть от 8 до 100 символов")
    String password
) {}
