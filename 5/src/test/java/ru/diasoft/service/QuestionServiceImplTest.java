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
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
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

    @BeforeEach
    void setUp() {
        questionService = new QuestionServiceImpl(questionDao, ioService, messageSource);
    }

    @Test
    void testGetFormattedQuestions() {
        List<Question> questions = Arrays.asList(
                new Question("Q1?", QuestionType.MULTIPLE_CHOICE,
                        Arrays.asList("A", "B"), "A"),
                new Question("Q2?", QuestionType.FREE_ANSWER, null, "Answer")
        );

        when(questionDao.loadQuestions()).thenReturn(questions);

        String result = questionService.getFormattedQuestions();

        assertNotNull(result);
        assertTrue(result.contains("=== Quiz Questions ==="));
        assertTrue(result.contains("Question 1: Q1?"));
        assertTrue(result.contains("a) A"));
        assertTrue(result.contains("b) B"));
        assertTrue(result.contains("Question 2: Q2?"));

        verify(questionDao, times(1)).loadQuestions();
    }

    @Test
    void testGetFormattedQuestionsEmpty() {
        when(questionDao.loadQuestions()).thenReturn(Collections.emptyList());

        String result = questionService.getFormattedQuestions();

        assertNotNull(result);
        assertTrue(result.contains("=== Quiz Questions ==="));

        verify(questionDao, times(1)).loadQuestions();
    }

    @Test
    void testDisplayQuestions() {
        List<Question> questions = Arrays.asList(
                new Question("Q1?", QuestionType.MULTIPLE_CHOICE,
                        Arrays.asList("A", "B"), "A")
        );

        when(questionDao.loadQuestions()).thenReturn(questions);

        questionService.displayQuestions();

        verify(questionDao, times(1)).loadQuestions();
        verify(ioService, atLeastOnce()).println(anyString());
    }
}