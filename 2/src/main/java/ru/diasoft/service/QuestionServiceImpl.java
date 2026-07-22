package ru.diasoft.service;

import org.springframework.stereotype.Service;
import ru.diasoft.dao.QuestionDao;
import ru.diasoft.model.Question;

import java.util.List;

@Service
public class QuestionServiceImpl implements QuestionService {

    private final QuestionDao questionDao;

    public QuestionServiceImpl(QuestionDao questionDao) {
        this.questionDao = questionDao;
    }

    @Override
    public List<Question> getAllQuestions() {
        return questionDao.loadQuestions();
    }

    @Override
    public void displayQuestion(int questionNumber, Question question) {
        System.out.println("\nQuestion " + questionNumber + ": " + question);
    }
}
