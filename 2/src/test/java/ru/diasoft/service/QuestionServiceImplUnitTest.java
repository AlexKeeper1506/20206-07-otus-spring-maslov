package ru.diasoft.service;

import ru.diasoft.dao.QuestionDao;
import ru.diasoft.model.Question;
import ru.diasoft.model.QuestionType;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.class)
public class QuestionServiceImplUnitTest {

    @Mock
    private QuestionDao questionDao;

    private QuestionServiceImpl questionService;

    @Before
    public void setUp() {
        questionService = new QuestionServiceImpl(questionDao);
    }

    @Test
    public void testGetAllQuestions() {
        List<Question> expectedQuestions = Arrays.asList(
                new Question("Q1?", QuestionType.MULTIPLE_CHOICE,
                        Arrays.asList("A", "B"), "A"),
                new Question("Q2?", QuestionType.FREE_ANSWER, null, "Answer")
        );

        when(questionDao.loadQuestions()).thenReturn(expectedQuestions);

        List<Question> actualQuestions = questionService.getAllQuestions();

        assertNotNull(actualQuestions);
        assertEquals(2, actualQuestions.size());
        assertEquals("Q1?", actualQuestions.get(0).getQuestionText());
        assertEquals("Q2?", actualQuestions.get(1).getQuestionText());

        verify(questionDao, times(1)).loadQuestions();
    }

    @Test
    public void testGetAllQuestionsEmpty() {
        when(questionDao.loadQuestions()).thenReturn(Collections.emptyList());

        List<Question> questions = questionService.getAllQuestions();

        assertNotNull(questions);
        assertTrue(questions.isEmpty());

        verify(questionDao, times(1)).loadQuestions();
    }

    @Test
    public void testGetAllQuestionsNull() {
        when(questionDao.loadQuestions()).thenReturn(null);

        List<Question> questions = questionService.getAllQuestions();

        assertNull(questions);

        verify(questionDao, times(1)).loadQuestions();
    }

    @Test
    public void testGetAllQuestionsMultipleCalls() {
        when(questionDao.loadQuestions()).thenReturn(new ArrayList<>());

        questionService.getAllQuestions();
        questionService.getAllQuestions();
        questionService.getAllQuestions();

        verify(questionDao, times(3)).loadQuestions();
    }

    @Test
    public void testDisplayQuestionDoesNotThrowException() {
        Question question = new Question("Test?", QuestionType.MULTIPLE_CHOICE,
                Arrays.asList("A", "B"), "A");

        // Should not throw any exception
        questionService.displayQuestion(1, question);
    }

    @Test
    public void testDisplayQuestionWithFreeAnswer() {
        Question question = new Question("Explain?", QuestionType.FREE_ANSWER,
                null, "Answer");

        // Should not throw any exception
        questionService.displayQuestion(2, question);
    }
}
