package ru.diasoft.service;

import ru.diasoft.model.Question;

import java.util.List;
import java.util.Map;

public interface EvaluatingService {
    void startTesting();
    int calculateScore(List<Question> questions, Map<Integer, String> studentAnswers);
}
