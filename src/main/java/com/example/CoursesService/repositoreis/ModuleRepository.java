package com.example.CoursesService.repositoreis;

import com.example.CoursesService.entities.Course;
import com.example.CoursesService.entities.Module;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ModuleRepository extends JpaRepository<Module, UUID> {
    List<Module> findByCourseOrderByOrderIndexAsc(Course course);

    Optional<Module> findByCourseAndTitle(Course course, String title);

    long countByCourse(Course course);
}