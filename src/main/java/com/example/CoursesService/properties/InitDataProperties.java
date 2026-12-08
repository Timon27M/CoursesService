package com.example.CoursesService.properties;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.init-data")
public record InitDataProperties(
        boolean enabled,
        String teacherEmail,
        String teacherPassword,
        String student1Email,
        String student2Email,
        String studentPassword
) {}