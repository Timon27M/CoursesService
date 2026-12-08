package com.example.CoursesService.controllers;

import com.example.CoursesService.dto.course.requests.CreateCourseRequest;
import com.example.CoursesService.dto.course.requests.UpdateCourseRequest;
import com.example.CoursesService.dto.course.responses.CourseShortResponse;
import com.example.CoursesService.dto.course.responses.CourseStructureResponse;
import com.example.CoursesService.dto.global.DefaultSuccessResponse;
import com.example.CoursesService.entities.Course;
import com.example.CoursesService.entities.User;
import com.example.CoursesService.enums.UserRole;
import com.example.CoursesService.exceptions.InvalidOperationException;
import com.example.CoursesService.services.CourseService;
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
@RequestMapping("/courses")
@RequiredArgsConstructor
public class CourseController {
    private final CourseService courseService;
    private final UserService userService;

    /**
     * Создание курса. Преподаватель = текущий пользователь из JWT.
     * Доступно TEACHER и ADMIN.
     */
    @PostMapping
    @PreAuthorize("hasAnyRole('TEACHER', 'ADMIN')")
    public ResponseEntity<CourseShortResponse> create(@Valid @RequestBody CreateCourseRequest request) {
        User current = userService.getCurrentUserById();

        Course course = courseService.createCourse(
                request.title(),
                request.description(),
                request.categoryId(),
                current.getUserId(),
                request.tagNames()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(CourseShortResponse.from(course));
    }

    /**
     * Список всех курсов (краткие карточки).
     */
    @GetMapping
    @Transactional(readOnly = true)
    public ResponseEntity<List<CourseShortResponse>> getAll() {
        List<CourseShortResponse> response = courseService.getAll().stream()
                .map(CourseShortResponse::from)
                .toList();
        return ResponseEntity.ok(response);
    }

    /**
     * Курс по id (краткая карточка).
     */
    @GetMapping("/{id}")
    @Transactional(readOnly = true)
    public ResponseEntity<CourseShortResponse> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(CourseShortResponse.from(courseService.getById(id)));
    }

    /**
     * Полная структура курса: модули + уроки.
     * Использует JOIN FETCH (getByIdWithStructure), чтобы обойти LazyInitializationException.
     */
    @GetMapping("/{id}/structure")
    @Transactional(readOnly = true)
    public ResponseEntity<CourseStructureResponse> getStructure(@PathVariable UUID id) {
        Course course = courseService.getByIdWithStructure(id);
        return ResponseEntity.ok(CourseStructureResponse.from(course));
    }

    /**
     * Курсы по категории.
     */
    @GetMapping("/by-category/{categoryId}")
    @Transactional(readOnly = true)
    public ResponseEntity<List<CourseShortResponse>> getByCategory(@PathVariable UUID categoryId) {
        List<CourseShortResponse> response = courseService.getByCategory(categoryId).stream()
                .map(CourseShortResponse::from)
                .toList();
        return ResponseEntity.ok(response);
    }

    /**
     * Курсы по преподавателю.
     */
    @GetMapping("/by-teacher/{teacherId}")
    @Transactional(readOnly = true)
    public ResponseEntity<List<CourseShortResponse>> getByTeacher(@PathVariable UUID teacherId) {
        List<CourseShortResponse> response = courseService.getByTeacher(teacherId).stream()
                .map(CourseShortResponse::from)
                .toList();
        return ResponseEntity.ok(response);
    }

    /**
     * Курсы по тегу.
     */
    @GetMapping("/by-tag")
    @Transactional(readOnly = true)
    public ResponseEntity<List<CourseShortResponse>> getByTag(@RequestParam String name) {
        List<CourseShortResponse> response = courseService.getByTag(name).stream()
                .map(CourseShortResponse::from)
                .toList();
        return ResponseEntity.ok(response);
    }

    /**
     * Обновление курса. Только владелец-преподаватель или ADMIN.
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('TEACHER', 'ADMIN')")
    public ResponseEntity<CourseShortResponse> update(@PathVariable UUID id,
                                                      @Valid @RequestBody UpdateCourseRequest request) {
        ensureOwnerOrAdmin(id);
        Course updated = courseService.updateCourse(
                id, request.title(), request.description(), request.tagNames());
        return ResponseEntity.ok(CourseShortResponse.from(updated));
    }

    /**
     * Удаление курса. Только владелец-преподаватель или ADMIN.
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('TEACHER', 'ADMIN')")
    public ResponseEntity<DefaultSuccessResponse> delete(@PathVariable UUID id) {
        ensureOwnerOrAdmin(id);
        courseService.deleteCourse(id);
        return ResponseEntity.ok(new DefaultSuccessResponse("Курс удалён"));
    }

    /**
     * Добавить тег к курсу.
     */
    @PostMapping("/{id}/tags")
    @PreAuthorize("hasAnyRole('TEACHER', 'ADMIN')")
    public ResponseEntity<CourseShortResponse> addTag(@PathVariable UUID id,
                                                      @RequestParam String name) {
        ensureOwnerOrAdmin(id);
        Course updated = courseService.addTag(id, name);
        return ResponseEntity.ok(CourseShortResponse.from(updated));
    }

    /**
     * Удалить тег из курса.
     */
    @DeleteMapping("/{id}/tags")
    @PreAuthorize("hasAnyRole('TEACHER', 'ADMIN')")
    public ResponseEntity<CourseShortResponse> removeTag(@PathVariable UUID id,
                                                         @RequestParam String name) {
        ensureOwnerOrAdmin(id);
        Course updated = courseService.removeTag(id, name);
        return ResponseEntity.ok(CourseShortResponse.from(updated));
    }

    // ======================== helpers ========================

    /**
     * Проверка: текущий пользователь — владелец курса (преподаватель) или ADMIN.
     */
    private void ensureOwnerOrAdmin(UUID courseId) {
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
}