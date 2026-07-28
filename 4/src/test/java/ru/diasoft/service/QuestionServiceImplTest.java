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

import java.util.Arrays;
import java.util.List;
import java.util.Locale;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class QuestionServiceImplTest {

    @Mock
    private QuestionDao questionDao;

    @Mock
    private IOService ioService;

    @Mock
    private MessageSource messageSource;

    private QuestionServiceImpl questionService;
    private Locale locale;

    @BeforeEach
    void setUp() {
        locale = new Locale("en");
        questionService = new QuestionServiceImpl(questionDao, ioService, messageSource, locale);
    }

    @Test
    void testDisplayQuestions() {
        List<Question> questions = Arrays.asList(
                new Question(
                        "Q1?",
                        QuestionType.MULTIPLE_CHOICE,
                        Arrays.asList("A", "B"),
                        "A"
                ),
                new Question("Q2?", QuestionType.FREE_ANSWER, null, "Answer")
        );

        when(questionDao.loadQuestions()).thenReturn(questions);
        when(messageSource.getMessage(eq("quiz.title"), any(), eq(locale)))
                .thenReturn("=== Quiz Questions ===");
        when(messageSource.getMessage(eq("question.number"), any(), eq(locale)))
                .thenReturn("Question 1")
                .thenReturn("Question 2");

        questionService.displayQuestions();

        verify(questionDao, times(1)).loadQuestions();
        verify(ioService, atLeastOnce()).println(anyString());
    }
}
