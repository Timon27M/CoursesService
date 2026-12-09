package com.example.CoursesService.integration;

import com.example.CoursesService.AbstractIntegrationTest;
import com.example.CoursesService.entities.Course;
import com.example.CoursesService.entities.Enrollment;
import com.example.CoursesService.entities.User;
import com.example.CoursesService.enums.EnrollmentStatus;
import com.example.CoursesService.exceptions.AlreadyEnrolledException;
import com.example.CoursesService.exceptions.EnrollmentNotFoundException;
import com.example.CoursesService.exceptions.InvalidOperationException;
import com.example.CoursesService.services.EnrollmentService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class EnrollmentIntegrationTest extends AbstractIntegrationTest {

    @Autowired private TestDataFactory factory;
    @Autowired private EnrollmentService enrollmentService;

    @Test
    void enrollStudent_success() {
        User teacher = factory.createTeacher();
        User student = factory.createStudent();
        Course course = factory.createCourse(teacher);

        Enrollment enrollment = enrollmentService.enrollStudent(course.getId(), student.getUserId());

        assertThat(enrollment.getId()).isNotNull();
        assertThat(enrollment.getStatus()).isEqualTo(EnrollmentStatus.ACTIVE);
        assertThat(enrollmentService.isEnrolled(course.getId(), student.getUserId())).isTrue();
    }

    @Test
    void enrollStudent_duplicate_throws() {
        User teacher = factory.createTeacher();
        User student = factory.createStudent();
        Course course = factory.createCourse(teacher);
        enrollmentService.enrollStudent(course.getId(), student.getUserId());

        assertThatThrownBy(() -> enrollmentService.enrollStudent(course.getId(), student.getUserId()))
                .isInstanceOf(AlreadyEnrolledException.class);
    }

    @Test
    void enrollStudent_teacherRole_throws() {
        User teacher = factory.createTeacher();
        Course course = factory.createCourse(teacher);

        assertThatThrownBy(() -> enrollmentService.enrollStudent(course.getId(), teacher.getUserId()))
                .isInstanceOf(InvalidOperationException.class);
    }

    @Test
    void unenrollStudent_success() {
        User teacher = factory.createTeacher();
        User student = factory.createStudent();
        Course course = factory.createCourse(teacher);
        enrollmentService.enrollStudent(course.getId(), student.getUserId());

        enrollmentService.unenrollStudent(course.getId(), student.getUserId());

        assertThat(enrollmentService.isEnrolled(course.getId(), student.getUserId())).isFalse();
    }

    @Test
    void unenrollStudent_notEnrolled_throws() {
        User teacher = factory.createTeacher();
        User student = factory.createStudent();
        Course course = factory.createCourse(teacher);

        assertThatThrownBy(() -> enrollmentService.unenrollStudent(course.getId(), student.getUserId()))
                .isInstanceOf(EnrollmentNotFoundException.class);
    }

    @Test
    void updateStatus_changesToCompleted() {
        User teacher = factory.createTeacher();
        User student = factory.createStudent();
        Course course = factory.createCourse(teacher);
        Enrollment enrollment = enrollmentService.enrollStudent(course.getId(), student.getUserId());

        Enrollment updated = enrollmentService.updateStatus(enrollment.getId(), EnrollmentStatus.COMPLETED);

        assertThat(updated.getStatus()).isEqualTo(EnrollmentStatus.COMPLETED);
    }
}