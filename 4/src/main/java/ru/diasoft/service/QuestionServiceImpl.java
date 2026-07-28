package ru.diasoft.service;

import ru.diasoft.dao.QuestionDao;
import ru.diasoft.io.IOService;
import ru.diasoft.model.Question;
import org.springframework.context.MessageSource;
import org.springframework.stereotype.Service;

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
            MessageSource messageSource,
            Locale locale
    ) {
        this.questionDao = questionDao;
        this.ioService = ioService;
        this.messageSource = messageSource;
        this.locale = locale;
    }

    @Override
    public void displayQuestions() {
        List<Question> questions = questionDao.loadQuestions();

        ioService.println(messageSource.getMessage("quiz.title", null, locale));
        ioService.println("");

        for (int i = 0; i < questions.size(); i++) {
            String questionNumber = messageSource.getMessage(
                    "question.number",
                    new Object[]{i + 1},
                    locale
            );
            ioService.println(questionNumber + ":");
            displayQuestion(questions.get(i));
        }
    }

    private void displayQuestion(Question question) {
        ioService.print(question.getQuestionText());
        ioService.println("");

        List<String> options = question.getOptions();
        if (!options.isEmpty()) {
            for (int i = 0; i < options.size(); i++) {
                ioService.println("  " + (char)('a' + i) + ") " + options.get(i));
            }
        }

        ioService.println("");
    }
}
