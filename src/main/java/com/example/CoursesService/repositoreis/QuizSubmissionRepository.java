package com.example.CoursesService.repositoreis;

import com.example.CoursesService.entities.Quiz;
import com.example.CoursesService.entities.QuizSubmission;
import com.example.CoursesService.entities.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface QuizSubmissionRepository extends JpaRepository<QuizSubmission, UUID> {
    List<QuizSubmission> findByQuiz(Quiz quiz);

    List<QuizSubmission> findByStudent(User student);

    List<QuizSubmission> findByQuizAndStudent(Quiz quiz, User student);
}