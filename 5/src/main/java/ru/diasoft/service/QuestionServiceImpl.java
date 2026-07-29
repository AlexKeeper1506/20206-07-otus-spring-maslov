package ru.diasoft.service;

import org.springframework.context.MessageSource;
import org.springframework.stereotype.Service;
import ru.diasoft.dao.QuestionDao;
import ru.diasoft.io.IOService;
import ru.diasoft.model.Question;

import java.util.List;
import java.util.Locale;

@Service
public class QuestionServiceImpl implements QuestionService {

    private final QuestionDao questionDao;
    private final IOService ioService;
    private final MessageSource messageSource;
    private final Locale locale;

    public QuestionServiceImpl(
            QuestionDao questionDao,
            IOService ioService,
            MessageSource messageSource
    ) {
        this.questionDao = questionDao;
        this.ioService = ioService;
        this.messageSource = messageSource;
        this.locale = Locale.ENGLISH;
    }

    @Override
    public void displayQuestions() {
        List<Question> questions = questionDao.loadQuestions();
        ioService.println("=== Quiz Questions ===\n");
        for (int i = 0; i < questions.size(); i++) {
            ioService.println("Question " + (i + 1) + ":");
            displayQuestion(questions.get(i));
        }
    }

    @Override
    public String getFormattedQuestions() {
        StringBuilder result = new StringBuilder();
        List<Question> questions = questionDao.loadQuestions();

        result.append("=== Quiz Questions ===\n\n");
        for (int i = 0; i < questions.size(); i++) {
            Question question = questions.get(i);
            result.append("Question ")
                    .append(i + 1)
                    .append(": ")
                    .append(question.getQuestionText())
                    .append("\n");

            if (question.getOptions() != null && !question.getOptions().isEmpty()) {
                for (int j = 0; j < question.getOptions().size(); j++) {
                    result.append("  ")
                            .append((char)('a' + j))
                            .append(") ")
                            .append(question.getOptions().get(j))
                            .append("\n");
                }
            }

            result.append("\n");
        }

        return result.toString();
    }

    private void displayQuestion(Question question) {
        ioService.print(question.getQuestionText());
        ioService.println("");

        if (question.getOptions() != null && !question.getOptions().isEmpty()) {
            for (int i = 0; i < question.getOptions().size(); i++) {
                ioService.println("  " + (char)('a' + i) + ") " + question.getOptions().get(i));
            }
        }

        ioService.println("");
    }
}