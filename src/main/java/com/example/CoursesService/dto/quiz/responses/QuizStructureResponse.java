package com.example.CoursesService.dto.quiz.responses;

import com.example.CoursesService.entities.Question;
import com.example.CoursesService.entities.Quiz;
import com.example.CoursesService.enums.QuestionType;

import java.util.List;
import java.util.UUID;

public record QuizStructureResponse(
        UUID id,
        UUID moduleId,
        String title,
        Integer timeLimit,
        List<QuestionDto> questions
) {
    public record QuestionDto(
            UUID id,
            String text,
            QuestionType type,
            List<OptionDto> options
    ) {}

    public record OptionDto(
            UUID id,
            String text,
            boolean isCorrect
    ) {}

    public static QuizStructureResponse from(Quiz quiz, List<Question> questions) {
        List<QuestionDto> questionDtos = questions.stream()
                .map(q -> new QuestionDto(
                        q.getId(),
                        q.getText(),
                        q.getType(),
                        q.getOptions().stream()
                                .map(o -> new OptionDto(o.getId(), o.getText(), o.isCorrect()))
                                .toList()
                ))
                .toList();

        return new QuizStructureResponse(
                quiz.getId(),
                quiz.getModule().getId(),
                quiz.getTitle(),
                quiz.getTimeLimit(),
                questionDtos
        );
    }
}