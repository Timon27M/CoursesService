package com.example.CoursesService.repositoreis;

import com.example.CoursesService.entities.Course;
import com.example.CoursesService.entities.CourseReview;
import com.example.CoursesService.entities.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface CourseReviewRepository extends JpaRepository<CourseReview, UUID> {
    List<CourseReview> findByCourse(Course course);

    List<CourseReview> findByStudent(User student);

    long countByCourse(Course course);

    Optional<CourseReview> findByCourseAndStudent(Course course, User student);

    boolean existsByCourseAndStudent(Course course, User student);
}