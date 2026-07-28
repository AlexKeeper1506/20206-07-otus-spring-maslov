package ru.diasoft.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.MessageSource;
import ru.diasoft.dao.QuestionDao;
import ru.diasoft.io.IOService;
import ru.diasoft.model.Question;
import ru.diasoft.model.QuestionType;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class EvaluatingServiceImplTest {

    @Mock
    private QuestionDao questionDao;

    @Mock
    private IOService ioService;

    @Mock
    private MessageSource messageSource;

    private EvaluatingService evaluatingService;
    private Locale locale;
    private List<Question> questions;

    @BeforeEach
    void setUp() {
        locale = new Locale("en");
        evaluatingService = new EvaluatingServiceImpl(questionDao, ioService, messageSource, locale, 3);

        questions = Arrays.asList(
                new Question("Capital of France?", QuestionType.MULTIPLE_CHOICE,
                        Arrays.asList("Paris", "London", "Berlin", "Madrid"), "Paris"),
                new Question("2 + 2 = ?", QuestionType.MULTIPLE_CHOICE,
                        Arrays.asList("3", "4", "5", "6"), "4"),
                new Question("Largest planet?", QuestionType.MULTIPLE_CHOICE,
                        Arrays.asList("Jupiter", "Saturn", "Earth", "Mars"), "Jupiter"),
                new Question("Write once run anywhere?", QuestionType.MULTIPLE_CHOICE,
                        Arrays.asList("Java", "Python", "JavaScript", "C++"), "Java"),
                new Question("Explain OOP?", QuestionType.FREE_ANSWER,
                        null, "Object-oriented programming")
        );
    }

    @Test
    void testCalculateScoreAllCorrect() {
        Map<Integer, String> answers = new HashMap<>();
        answers.put(0, "Paris");
        answers.put(1, "4");
        answers.put(2, "Jupiter");
        answers.put(3, "Java");
        answers.put(4, "Object-oriented programming");

        // Use reflection to access private method
        int score = evaluatingService.calculateScore(questions, answers);
        assertEquals(5, score);
    }

    @Test
    void testCalculateScoreAllIncorrect() {
        Map<Integer, String> answers = new HashMap<>();
        answers.put(0, "London");
        answers.put(1, "3");
        answers.put(2, "Mars");
        answers.put(3, "Python");
        answers.put(4, "Wrong answer");

        int score = evaluatingService.calculateScore(questions, answers);
        assertEquals(0, score);
    }

    @Test
    void testCalculateScoreNullAnswers() {
        int score = evaluatingService.calculateScore(questions, null);
        assertEquals(0, score);
    }
}
