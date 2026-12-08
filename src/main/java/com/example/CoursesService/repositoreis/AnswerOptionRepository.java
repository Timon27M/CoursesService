package com.example.CoursesService.repositoreis;

import com.example.CoursesService.entities.AnswerOption;
import com.example.CoursesService.entities.Question;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface AnswerOptionRepository extends JpaRepository<AnswerOption, UUID> {
    List<AnswerOption> findByQuestion(Question question);

    List<AnswerOption> findByQuestionAndIsCorrectTrue(Question question);

    long countByQuestion(Question question);
}