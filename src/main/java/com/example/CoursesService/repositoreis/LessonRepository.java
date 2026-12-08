package com.example.CoursesService.repositoreis;

import com.example.CoursesService.entities.Lesson;
import com.example.CoursesService.entities.Module;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface LessonRepository extends JpaRepository<Lesson, UUID> {
    List<Lesson> findByModule(Module module);

    Optional<Lesson> findByModuleAndTitle(Module module, String title);

    long countByModule(Module module);
}