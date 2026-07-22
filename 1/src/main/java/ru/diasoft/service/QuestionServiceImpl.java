package ru.diasoft.service;

import ru.diasoft.dao.QuestionDao;
import ru.diasoft.model.Question;

import java.io.PrintStream;
import java.util.List;

public class QuestionServiceImpl implements QuestionService {

    private QuestionDao questionDao;
    private PrintStream output;

    public void setQuestionDao(QuestionDao questionDao) {
        this.questionDao = questionDao;
    }

    public void setOutput(PrintStream output) {
        this.output = output;
    }

    @Override
    public List<Question> getAllQuestions() {
        return questionDao.loadQuestions();
    }

    @Override
    public void displayQuestions() {
        List<Question> questions = getAllQuestions();
        output.println("=== Quiz Questions ===\n");

        for (int i = 0; i < questions.size(); i++) {
            output.println("Question " + (i + 1) + ":");
            output.println(questions.get(i));
        }
    }
}
