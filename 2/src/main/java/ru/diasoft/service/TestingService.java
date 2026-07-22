package ru.diasoft.service;

import ru.diasoft.model.Question;
import ru.diasoft.model.Student;

import java.util.List;
import java.util.Map;

public interface TestingService {
    void startTesting();
    Student getStudentInfo();
    void displayResult(Student student, List<Question> questions, Map<Integer, String> studentAnswers);
    int calculateScore(List<Question> questions, Map<Integer, String> studentAnswers);
    boolean isPassed(int score, int totalQuestions);
}
