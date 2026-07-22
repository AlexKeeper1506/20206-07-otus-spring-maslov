package ru.diasoft.dao;

import ru.diasoft.model.Question;
import java.util.List;

public interface QuestionDao {
    List<Question> loadQuestions();
}
