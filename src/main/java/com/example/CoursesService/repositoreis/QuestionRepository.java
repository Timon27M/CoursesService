package com.example.CoursesService.repositoreis;

import com.example.CoursesService.entities.Question;
import com.example.CoursesService.entities.Quiz;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface QuestionRepository extends JpaRepository<Question, UUID> {
    List<Question> findByQuiz(Quiz quiz);

    long countByQuiz(Quiz quiz);
}