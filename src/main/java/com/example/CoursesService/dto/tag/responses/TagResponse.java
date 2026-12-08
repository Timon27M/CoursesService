package com.example.CoursesService.dto.tag.responses;

import com.example.CoursesService.entities.Tag;

import java.time.LocalDateTime;
import java.util.UUID;

public record TagResponse(
        UUID id,
        String name,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public static TagResponse from(Tag tag) {
        return new TagResponse(
                tag.getId(),
                tag.getName(),
                tag.getCreatedAt(),
                tag.getUpdatedAt()
        );
    }
}