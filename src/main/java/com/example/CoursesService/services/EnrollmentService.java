package com.example.CoursesService.services;

import com.example.CoursesService.entities.Course;
import com.example.CoursesService.entities.Enrollment;
import com.example.CoursesService.entities.User;
import com.example.CoursesService.enums.EnrollmentStatus;
import com.example.CoursesService.enums.UserRole;
import com.example.CoursesService.exceptions.AlreadyEnrolledException;
import com.example.CoursesService.exceptions.EnrollmentNotFoundException;
import com.example.CoursesService.exceptions.InvalidOperationException;
import com.example.CoursesService.repositoreis.EnrollmentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class EnrollmentService {
    private final EnrollmentRepository enrollmentRepository;
    private final CourseService courseService;
    private final UserService userService;

    @Transactional
    public Enrollment enrollStudent(UUID courseId, UUID studentId) {
        User student = userService.getUserById(studentId);
        if (student.getUserRole() != UserRole.STUDENT) {
            throw new InvalidOperationException(
                    "Пользователь id=" + studentId + " не является студентом (роль: "
                            + student.getUserRole() + "). Запись на курс доступна только студентам.");
        }

        Course course = courseService.getById(courseId);

        if (enrollmentRepository.existsByCourseAndUser(course, student)) {
            throw new AlreadyEnrolledException(courseId, studentId);
        }

        Enrollment enrollment = new Enrollment(student, course);

        return enrollmentRepository.save(enrollment);
    }

    @Transactional
    public void unenrollStudent(UUID courseId, UUID studentId) {
        Course course = courseService.getById(courseId);
        User student = userService.getUserById(studentId);

        Enrollment enrollment = enrollmentRepository.findByCourseAndUser(course, student)
                .orElseThrow(() -> new EnrollmentNotFoundException(courseId, studentId));

        enrollmentRepository.delete(enrollment);
    }

    @Transactional
    public Enrollment updateStatus(UUID enrollmentId, EnrollmentStatus newStatus) {
        Enrollment enrollment = getById(enrollmentId);
        enrollment.setStatus(newStatus);
        return enrollmentRepository.save(enrollment);
    }

    @Transactional(readOnly = true)
    public Enrollment getById(UUID enrollmentId) {
        return enrollmentRepository.findById(enrollmentId)
                .orElseThrow(() -> new EnrollmentNotFoundException(enrollmentId));
    }

    @Transactional(readOnly = true)
    public List<Enrollment> getEnrollmentsByCourse(UUID courseId) {
        Course course = courseService.getById(courseId);
        return enrollmentRepository.findByCourse(course);
    }

    @Transactional(readOnly = true)
    public List<Enrollment> getEnrollmentsByStudent(UUID studentId) {
        User student = userService.getUserById(studentId);
        return enrollmentRepository.findByUser(student);
    }

    @Transactional(readOnly = true)
    public boolean isEnrolled(UUID courseId, UUID studentId) {
        Course course = courseService.getById(courseId);
        User student = userService.getUserById(studentId);
        return enrollmentRepository.existsByCourseAndUser(course, student);
    }
}