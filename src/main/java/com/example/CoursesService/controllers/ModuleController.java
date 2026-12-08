package com.example.CoursesService.controllers;

import com.example.CoursesService.dto.global.DefaultSuccessResponse;
import com.example.CoursesService.dto.module.requests.CreateModuleRequest;
import com.example.CoursesService.dto.module.requests.UpdateModuleRequest;
import com.example.CoursesService.dto.module.responses.ModuleResponse;
import com.example.CoursesService.entities.Course;
import com.example.CoursesService.entities.Module;
import com.example.CoursesService.entities.User;
import com.example.CoursesService.enums.UserRole;
import com.example.CoursesService.exceptions.InvalidOperationException;
import com.example.CoursesService.services.CourseService;
import com.example.CoursesService.services.ModuleService;
import com.example.CoursesService.services.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/courses/{courseId}/modules")
@RequiredArgsConstructor
public class ModuleController {
    private final ModuleService moduleService;
    private final CourseService courseService;
    private final UserService userService;

    /**
     * Список модулей курса (по возрастанию orderIndex).
     */
    @GetMapping
    @Transactional(readOnly = true)
    public ResponseEntity<List<ModuleResponse>> getModules(@PathVariable UUID courseId) {
        List<ModuleResponse> response = moduleService.getModulesByCourse(courseId).stream()
                .map(ModuleResponse::from)
                .toList();
        return ResponseEntity.ok(response);
    }

    /**
     * Добавление модуля в курс. Только владелец-преподаватель курса или ADMIN.
     */
    @PostMapping
    @PreAuthorize("hasAnyRole('TEACHER', 'ADMIN')")
    public ResponseEntity<ModuleResponse> addModule(@PathVariable UUID courseId,
                                                    @Valid @RequestBody CreateModuleRequest request) {
        ensureCourseOwnerOrAdmin(courseId);

        Module module = moduleService.addModuleToCourse(
                courseId, request.title(), request.description(), request.orderIndex());
        return ResponseEntity.status(HttpStatus.CREATED).body(ModuleResponse.from(module));
    }

    /**
     * Модуль по id.
     */
    @GetMapping("/{moduleId}")
    @Transactional(readOnly = true)
    public ResponseEntity<ModuleResponse> getModule(@PathVariable UUID courseId,
                                                    @PathVariable UUID moduleId) {
        Module module = moduleService.getById(moduleId);
        ensureModuleBelongsToCourse(module, courseId);
        return ResponseEntity.ok(ModuleResponse.from(module));
    }

    /**
     * Обновление модуля. Только владелец-преподаватель курса или ADMIN.
     */
    @PutMapping("/{moduleId}")
    @PreAuthorize("hasAnyRole('TEACHER', 'ADMIN')")
    public ResponseEntity<ModuleResponse> updateModule(@PathVariable UUID courseId,
                                                       @PathVariable UUID moduleId,
                                                       @Valid @RequestBody UpdateModuleRequest request) {
        ensureCourseOwnerOrAdmin(courseId);

        Module module = moduleService.getById(moduleId);
        ensureModuleBelongsToCourse(module, courseId);

        Module updated = moduleService.updateModule(
                moduleId, request.title(), request.description(), request.orderIndex());
        return ResponseEntity.ok(ModuleResponse.from(updated));
    }

    /**
     * Удаление модуля. Только владелец-преподаватель курса или ADMIN.
     */
    @DeleteMapping("/{moduleId}")
    @PreAuthorize("hasAnyRole('TEACHER', 'ADMIN')")
    public ResponseEntity<DefaultSuccessResponse> deleteModule(@PathVariable UUID courseId,
                                                               @PathVariable UUID moduleId) {
        ensureCourseOwnerOrAdmin(courseId);

        Module module = moduleService.getById(moduleId);
        ensureModuleBelongsToCourse(module, courseId);

        moduleService.deleteModule(moduleId);
        return ResponseEntity.ok(new DefaultSuccessResponse("Модуль удалён"));
    }

    // ======================== helpers ========================

    private void ensureCourseOwnerOrAdmin(UUID courseId) {
        User current = userService.getCurrentUserById();
        if (current.getUserRole() == UserRole.ADMIN) {
            return;
        }
        Course course = courseService.getById(courseId);
        if (!course.getTeacher().getUserId().equals(current.getUserId())) {
            throw new InvalidOperationException(
                    "Пользователь id=" + current.getUserId()
                            + " не является владельцем курса id=" + courseId);
        }
    }

    private void ensureModuleBelongsToCourse(Module module, UUID courseId) {
        if (!module.getCourse().getId().equals(courseId)) {
            throw new InvalidOperationException(
                    "Модуль id=" + module.getId() + " не принадлежит курсу id=" + courseId);
        }
    }
}