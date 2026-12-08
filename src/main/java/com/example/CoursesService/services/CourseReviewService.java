package com.example.CoursesService.services;

import com.example.CoursesService.entities.Course;
import com.example.CoursesService.entities.CourseReview;
import com.example.CoursesService.entities.User;
import com.example.CoursesService.enums.UserRole;
import com.example.CoursesService.exceptions.AlreadyReviewedException;
import com.example.CoursesService.exceptions.CourseReviewNotFoundException;
import com.example.CoursesService.exceptions.InvalidOperationException;
import com.example.CoursesService.exceptions.InvalidRatingException;
import com.example.CoursesService.repositoreis.CourseReviewRepository;
import com.example.CoursesService.repositoreis.EnrollmentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CourseReviewService {
    private final CourseReviewRepository courseReviewRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final CourseService courseService;
    private final UserService userService;

    private static final int MIN_RATING = 1;
    private static final int MAX_RATING = 5;

    /**
     * Оставить отзыв на курс.
     * Проверки:
     *  - пользователь — STUDENT;
     *  - курс существует;
     *  - студент записан на курс (Enrollment существует);
     *  - студент ещё не оставлял отзыв на этот курс (unique в БД + проверка в сервисе);
     *  - rating в диапазоне 1..5.
     */
    @Transactional
    public CourseReview leaveReview(UUID studentId,
                                    UUID courseId,
                                    int rating,
                                    String comment) {
        User student = userService.getUserById(studentId);
        if (student.getUserRole() != UserRole.STUDENT) {
            throw new InvalidOperationException(
                    "Пользователь id=" + studentId + " не является студентом (роль: "
                            + student.getUserRole() + "). Оставлять отзывы могут только студенты.");
        }

        Course course = courseService.getById(courseId);

        if (!enrollmentRepository.existsByCourseAndUser(course, student)) {
            throw new InvalidOperationException(
                    "Студент id=" + studentId + " не записан на курс id=" + courseId
                            + ". Оставить отзыв можно только после записи на курс.");
        }

        if (courseReviewRepository.existsByCourseAndStudent(course, student)) {
            throw new AlreadyReviewedException(courseId, studentId);
        }

        validateRating(rating);

        CourseReview review = new CourseReview(course, student);
        review.setRating(rating);
        review.setComment(comment);

        return courseReviewRepository.save(review);
    }

    /**
     * Обновление отзыва (rating/comment). Автор отзыва и курс не меняются.
     */
    @Transactional
    public CourseReview updateReview(UUID reviewId, Integer newRating, String newComment) {
        CourseReview review = getById(reviewId);

        if (newRating != null) {
            validateRating(newRating);
            review.setRating(newRating);
        }
        if (newComment != null) {
            review.setComment(newComment);
        }

        return courseReviewRepository.save(review);
    }

    @Transactional
    public void deleteReview(UUID reviewId) {
        CourseReview review = getById(reviewId);
        courseReviewRepository.delete(review);
    }

    @Transactional(readOnly = true)
    public CourseReview getById(UUID reviewId) {
        return courseReviewRepository.findById(reviewId)
                .orElseThrow(() -> new CourseReviewNotFoundException(reviewId));
    }

    @Transactional(readOnly = true)
    public List<CourseReview> getByCourse(UUID courseId) {
        Course course = courseService.getById(courseId);
        return courseReviewRepository.findByCourse(course);
    }

    @Transactional(readOnly = true)
    public List<CourseReview> getByStudent(UUID studentId) {
        User student = userService.getUserById(studentId);
        return courseReviewRepository.findByStudent(student);
    }

    @Transactional(readOnly = true)
    public CourseReview getByCourseAndStudent(UUID courseId, UUID studentId) {
        Course course = courseService.getById(courseId);
        User student = userService.getUserById(studentId);
        return courseReviewRepository.findByCourseAndStudent(course, student)
                .orElseThrow(() -> new CourseReviewNotFoundException(
                        "Студент id=" + studentId + " не оставлял отзыв на курс id=" + courseId));
    }

    private void validateRating(int rating) {
        if (rating < MIN_RATING || rating > MAX_RATING) {
            throw new InvalidRatingException(rating);
        }
    }
}