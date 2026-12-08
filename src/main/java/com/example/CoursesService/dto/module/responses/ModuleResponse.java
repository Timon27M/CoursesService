package com.example.CoursesService.dto.module.responses;

import com.example.CoursesService.entities.Module;

import java.time.LocalDateTime;
import java.util.UUID;

public record ModuleResponse(
        UUID id,
        UUID courseId,
        String title,
        String description,
        Integer orderIndex,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public static ModuleResponse from(Module module) {
        return new ModuleResponse(
                module.getId(),
                module.getCourse().getId(),
                module.getTitle(),
                module.getDescription(),
                module.getOrderIndex(),
                module.getCreatedAt(),
                module.getUpdatedAt()
        );
    }
}