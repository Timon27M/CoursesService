package com.example.CoursesService.controllers;

import com.example.CoursesService.dto.global.DefaultSuccessResponse;
import com.example.CoursesService.dto.review.requests.LeaveReviewRequest;
import com.example.CoursesService.dto.review.requests.UpdateReviewRequest;
import com.example.CoursesService.dto.review.responses.CourseReviewResponse;
import com.example.CoursesService.entities.CourseReview;
import com.example.CoursesService.entities.User;
import com.example.CoursesService.enums.UserRole;
import com.example.CoursesService.exceptions.InvalidOperationException;
import com.example.CoursesService.services.CourseReviewService;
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
@RequestMapping("/courses/{courseId}/reviews")
@RequiredArgsConstructor
public class CourseReviewController {
    private final CourseReviewService courseReviewService;
    private final UserService userService;

    /**
     * Оставить отзыв на курс. Студент — сам (studentId из JWT).
     */
    @PostMapping
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<CourseReviewResponse> leaveReview(@PathVariable UUID courseId,
                                                            @Valid @RequestBody LeaveReviewRequest request) {
        User current = userService.getCurrentUserById();
        CourseReview review = courseReviewService.leaveReview(
                current.getUserId(), courseId, request.rating(), request.comment());
        return ResponseEntity.status(HttpStatus.CREATED).body(CourseReviewResponse.from(review));
    }

    /**
     * Список отзывов курса. Доступно всем аутентифицированным.
     */
    @GetMapping
    @Transactional(readOnly = true)
    public ResponseEntity<List<CourseReviewResponse>> getReviews(@PathVariable UUID courseId) {
        List<CourseReviewResponse> response = courseReviewService.getByCourse(courseId).stream()
                .map(CourseReviewResponse::from)
                .toList();
        return ResponseEntity.ok(response);
    }

    /**
     * Обновление отзыва. Автор отзыва или ADMIN.
     */
    @PutMapping("/{reviewId}")
    @PreAuthorize("hasAnyRole('STUDENT', 'ADMIN')")
    public ResponseEntity<CourseReviewResponse> updateReview(@PathVariable UUID courseId,
                                                             @PathVariable UUID reviewId,
                                                             @Valid @RequestBody UpdateReviewRequest request) {
        CourseReview review = courseReviewService.getById(reviewId);
        ensureReviewBelongsToCourse(review, courseId);
        ensureAuthorOrAdmin(review);

        CourseReview updated = courseReviewService.updateReview(
                reviewId, request.rating(), request.comment());
        return ResponseEntity.ok(CourseReviewResponse.from(updated));
    }

    /**
     * Удаление отзыва. Автор отзыва или ADMIN.
     */
    @DeleteMapping("/{reviewId}")
    @PreAuthorize("hasAnyRole('STUDENT', 'ADMIN')")
    public ResponseEntity<DefaultSuccessResponse> deleteReview(@PathVariable UUID courseId,
                                                               @PathVariable UUID reviewId) {
        CourseReview review = courseReviewService.getById(reviewId);
        ensureReviewBelongsToCourse(review, courseId);
        ensureAuthorOrAdmin(review);

        courseReviewService.deleteReview(reviewId);
        return ResponseEntity.ok(new DefaultSuccessResponse("Отзыв удалён"));
    }

    // ======================== helpers ========================

    private void ensureReviewBelongsToCourse(CourseReview review, UUID courseId) {
        if (!review.getCourse().getId().equals(courseId)) {
            throw new InvalidOperationException(
                    "Отзыв id=" + review.getId() + " не принадлежит курсу id=" + courseId);
        }
    }

    private void ensureAuthorOrAdmin(CourseReview review) {
        User current = userService.getCurrentUserById();
        if (current.getUserRole() == UserRole.ADMIN) {
            return;
        }
        if (!review.getStudent().getUserId().equals(current.getUserId())) {
            throw new InvalidOperationException(
                    "Пользователь id=" + current.getUserId()
                            + " не является автором отзыва id=" + review.getId());
        }
    }
}