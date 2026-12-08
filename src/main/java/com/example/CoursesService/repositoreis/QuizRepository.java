package com.example.CoursesService.repositoreis;

import com.example.CoursesService.entities.Module;
import com.example.CoursesService.entities.Quiz;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface QuizRepository extends JpaRepository<Quiz, UUID> {
    Optional<Quiz> findByModule(Module module);

    boolean existsByModule(Module module);
}