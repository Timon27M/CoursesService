package com.example.CoursesService.repositoreis;

import com.example.CoursesService.entities.Assignment;
import com.example.CoursesService.entities.Lesson;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface AssignmentRepository extends JpaRepository<Assignment, UUID> {
    List<Assignment> findByLesson(Lesson lesson);

    long countByLesson(Lesson lesson);
}