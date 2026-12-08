package com.example.CoursesService.controllers;

import com.example.CoursesService.dto.enrollment.responses.EnrollmentResponse;
import com.example.CoursesService.dto.review.responses.CourseReviewResponse;
import com.example.CoursesService.dto.submission.responses.SubmissionResponse;
import com.example.CoursesService.entities.User;
import com.example.CoursesService.enums.UserRole;
import com.example.CoursesService.exceptions.InvalidOperationException;
import com.example.CoursesService.services.CourseReviewService;
import com.example.CoursesService.services.EnrollmentService;
import com.example.CoursesService.services.SubmissionService;
import com.example.CoursesService.services.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/students/{studentId}/enrollments")
@RequiredArgsConstructor
public class StudentController {
    private final EnrollmentService enrollmentService;
    private final UserService userService;
    private final SubmissionService submissionService;
    private final CourseReviewService courseReviewService;

    /**
     * Список записей (курсов) студента.
     * Доступно: сам студент или ADMIN.
     */
    @GetMapping
    @PreAuthorize("hasAnyRole('STUDENT', 'ADMIN')")
    @Transactional(readOnly = true)
    public ResponseEntity<List<EnrollmentResponse>> getStudentEnrollments(@PathVariable UUID studentId) {
        ensureSelfOrAdmin(studentId);
        List<EnrollmentResponse> response = enrollmentService.getEnrollmentsByStudent(studentId).stream()
                .map(EnrollmentResponse::from)
                .toList();
        return ResponseEntity.ok(response);
    }

    private void ensureSelfOrAdmin(UUID studentId) {
        User current = userService.getCurrentUserById();
        if (current.getUserRole() == UserRole.ADMIN) {
            return;
        }
        if (!current.getUserId().equals(studentId)) {
            throw new InvalidOperationException(
                    "Пользователь id=" + current.getUserId()
                            + " не может просматривать записи студента id=" + studentId);
        }
    }

    /**
     * Список решений студента (все сданные работы).
     * Доступно: сам студент или ADMIN.
     */
    @GetMapping("/submissions")
    @PreAuthorize("hasAnyRole('STUDENT', 'ADMIN')")
    @Transactional(readOnly = true)
    public ResponseEntity<List<SubmissionResponse>> getStudentSubmissions(@PathVariable UUID studentId) {
        ensureSelfOrAdmin(studentId);
        List<SubmissionResponse> response =
                submissionService.getByStudent(studentId).stream()
                        .map(SubmissionResponse::from)
                        .toList();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/reviews")
    @PreAuthorize("hasAnyRole('STUDENT', 'ADMIN')")
    @Transactional(readOnly = true)
    public ResponseEntity<List<CourseReviewResponse>> getStudentReviews(@PathVariable UUID studentId) {
        ensureSelfOrAdmin(studentId);
        List<CourseReviewResponse> response =
                courseReviewService.getByStudent(studentId).stream()
                        .map(CourseReviewResponse::from)
                        .toList();
        return ResponseEntity.ok(response);
    }
}