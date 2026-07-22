package ru.diasoft.service;

import ru.diasoft.model.Question;
import java.util.List;

public interface QuestionService {
    List<Question> getAllQuestions();
    void displayQuestion(int questionNumber, Question question);
}
