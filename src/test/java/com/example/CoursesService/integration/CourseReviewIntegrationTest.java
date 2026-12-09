package com.example.CoursesService.integration;

import com.example.CoursesService.AbstractIntegrationTest;
import com.example.CoursesService.entities.Course;
import com.example.CoursesService.entities.CourseReview;
import com.example.CoursesService.entities.User;
import com.example.CoursesService.exceptions.AlreadyReviewedException;
import com.example.CoursesService.exceptions.InvalidOperationException;
import com.example.CoursesService.exceptions.InvalidRatingException;
import com.example.CoursesService.services.CourseReviewService;
import com.example.CoursesService.services.EnrollmentService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CourseReviewIntegrationTest extends AbstractIntegrationTest {

    @Autowired private TestDataFactory factory;
    @Autowired private EnrollmentService enrollmentService;
    @Autowired private CourseReviewService courseReviewService;

    @Test
    void leaveReview_success() {
        User teacher = factory.createTeacher();
        User student = factory.createStudent();
        Course course = factory.createCourse(teacher);
        enrollmentService.enrollStudent(course.getId(), student.getUserId());

        CourseReview review = courseReviewService.leaveReview(
                student.getUserId(), course.getId(), 5, "Great!");

        assertThat(review.getId()).isNotNull();
        assertThat(review.getRating()).isEqualTo(5);
    }

    @Test
    void leaveReview_notEnrolled_throws() {
        User teacher = factory.createTeacher();
        User student = factory.createStudent();
        Course course = factory.createCourse(teacher);

        assertThatThrownBy(() -> courseReviewService.leaveReview(
                student.getUserId(), course.getId(), 5, "Great!"))
                .isInstanceOf(InvalidOperationException.class);
    }

    @Test
    void leaveReview_duplicate_throws() {
        User teacher = factory.createTeacher();
        User student = factory.createStudent();
        Course course = factory.createCourse(teacher);
        enrollmentService.enrollStudent(course.getId(), student.getUserId());
        courseReviewService.leaveReview(student.getUserId(), course.getId(), 5, "Great!");

        assertThatThrownBy(() -> courseReviewService.leaveReview(
                student.getUserId(), course.getId(), 4, "Again"))
                .isInstanceOf(AlreadyReviewedException.class);
    }

    @Test
    void leaveReview_invalidRating_throws() {
        User teacher = factory.createTeacher();
        User student = factory.createStudent();
        Course course = factory.createCourse(teacher);
        enrollmentService.enrollStudent(course.getId(), student.getUserId());

        assertThatThrownBy(() -> courseReviewService.leaveReview(
                student.getUserId(), course.getId(), 10, "Too high"))
                .isInstanceOf(InvalidRatingException.class);
    }
}