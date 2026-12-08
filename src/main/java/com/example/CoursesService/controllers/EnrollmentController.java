package com.example.CoursesService.controllers;

import com.example.CoursesService.dto.enrollment.requests.UpdateEnrollmentStatusRequest;
import com.example.CoursesService.dto.enrollment.responses.EnrollmentResponse;
import com.example.CoursesService.dto.global.DefaultSuccessResponse;
import com.example.CoursesService.entities.Course;
import com.example.CoursesService.entities.Enrollment;
import com.example.CoursesService.entities.User;
import com.example.CoursesService.enums.UserRole;
import com.example.CoursesService.exceptions.InvalidOperationException;
import com.example.CoursesService.services.CourseService;
import com.example.CoursesService.services.EnrollmentService;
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
@RequestMapping("/courses/{courseId}/enrollments")
@RequiredArgsConstructor
public class EnrollmentController {
    private final EnrollmentService enrollmentService;
    private final CourseService courseService;
    private final UserService userService;

    /**
     * Запись текущего студента на курс.
     * studentId берётся из JWT — студент не может записать другого.
     */
    @PostMapping
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<EnrollmentResponse> enroll(@PathVariable UUID courseId) {
        User current = userService.getCurrentUserById();
        Enrollment enrollment = enrollmentService.enrollStudent(courseId, current.getUserId());
        return ResponseEntity.status(HttpStatus.CREATED).body(EnrollmentResponse.from(enrollment));
    }

    /**
     * Отписка текущего студента от курса (или ADMIN — за любого).
     * Если ADMIN — можно передать ?studentId=... ; иначе игнорируется и берётся текущий.
     */
    @DeleteMapping
    @PreAuthorize("hasAnyRole('STUDENT', 'ADMIN')")
    public ResponseEntity<DefaultSuccessResponse> unenroll(@PathVariable UUID courseId,
                                                           @RequestParam(required = false) UUID studentId) {
        User current = userService.getCurrentUserById();
        UUID targetId = resolveTargetStudentId(current, studentId);
        enrollmentService.unenrollStudent(courseId, targetId);
        return ResponseEntity.ok(new DefaultSuccessResponse("Отписка от курса выполнена"));
    }

    /**
     * Список записей на курс (студенты курса).
     * Доступно владельцу-преподавателю курса или ADMIN.
     */
    @GetMapping
    @PreAuthorize("hasAnyRole('TEACHER', 'ADMIN')")
    @Transactional(readOnly = true)
    public ResponseEntity<List<EnrollmentResponse>> getEnrollments(@PathVariable UUID courseId) {
        ensureCourseOwnerOrAdmin(courseId);
        List<EnrollmentResponse> response = enrollmentService.getEnrollmentsByCourse(courseId).stream()
                .map(EnrollmentResponse::from)
                .toList();
        return ResponseEntity.ok(response);
    }

    /**
     * Смена статуса записи (ACTIVE -> COMPLETED).
     * Доступно владельцу-преподавателю курса или ADMIN.
     */
    @PatchMapping("/{enrollmentId}/status")
    @PreAuthorize("hasAnyRole('TEACHER', 'ADMIN')")
    public ResponseEntity<EnrollmentResponse> updateStatus(@PathVariable UUID courseId,
                                                           @PathVariable UUID enrollmentId,
                                                           @Valid @RequestBody UpdateEnrollmentStatusRequest request) {
        ensureCourseOwnerOrAdmin(courseId);

        Enrollment enrollment = enrollmentService.getById(enrollmentId);
        ensureEnrollmentBelongsToCourse(enrollment, courseId);

        Enrollment updated = enrollmentService.updateStatus(enrollmentId, request.status());
        return ResponseEntity.ok(EnrollmentResponse.from(updated));
    }

    // ======================== helpers ========================

    private UUID resolveTargetStudentId(User current, UUID requestedStudentId) {
        if (current.getUserRole() == UserRole.ADMIN) {
            if (requestedStudentId == null) {
                throw new InvalidOperationException(
                        "ADMIN должен указать studentId для отписки другого пользователя");
            }
            return requestedStudentId;
        }
        // STUDENT может отписать только себя
        if (requestedStudentId != null && !requestedStudentId.equals(current.getUserId())) {
            throw new InvalidOperationException(
                    "Студент может отписать только себя");
        }
        return current.getUserId();
    }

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

    private void ensureEnrollmentBelongsToCourse(Enrollment enrollment, UUID courseId) {
        if (!enrollment.getCourse().getId().equals(courseId)) {
            throw new InvalidOperationException(
                    "Запись id=" + enrollment.getId() + " не принадлежит курсу id=" + courseId);
        }
    }
}