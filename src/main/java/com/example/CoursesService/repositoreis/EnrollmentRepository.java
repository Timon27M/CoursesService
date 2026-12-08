package com.example.CoursesService.repositoreis;

import com.example.CoursesService.entities.Course;
import com.example.CoursesService.entities.Enrollment;
import com.example.CoursesService.entities.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface EnrollmentRepository extends JpaRepository<Enrollment, UUID> {
    List<Enrollment> findByCourse(Course course);

    List<Enrollment> findByUser(User user);

    Optional<Enrollment> findByCourseAndUser(Course course, User user);

    boolean existsByCourseAndUser(Course course, User user);

    long countByCourse(Course course);
}