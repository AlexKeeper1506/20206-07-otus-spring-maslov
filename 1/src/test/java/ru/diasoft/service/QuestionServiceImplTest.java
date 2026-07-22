package ru.diasoft.service;

import ru.diasoft.dao.QuestionDao;
import ru.diasoft.model.Question;
import ru.diasoft.model.QuestionType;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.class)
public class QuestionServiceImplTest {

    @Mock
    private QuestionDao questionDao;

    private QuestionServiceImpl questionService;
    private ByteArrayOutputStream outputStream;

    @Before
    public void setUp() {
        questionService = new QuestionServiceImpl();
        questionService.setQuestionDao(questionDao);
        outputStream = new ByteArrayOutputStream();
        questionService.setOutput(new PrintStream(outputStream));
    }

    @Test
    public void testGetAllQuestions() {
        // Given
        List<Question> expectedQuestions = Arrays.asList(
                new Question("Test question?", QuestionType.MULTIPLE_CHOICE,
                        Arrays.asList("Option A", "Option B")),
                new Question("Explain something", QuestionType.FREE_ANSWER, null)
        );

        when(questionDao.loadQuestions()).thenReturn(expectedQuestions);

        // When
        List<Question> actualQuestions = questionService.getAllQuestions();

        // Then
        assertNotNull(actualQuestions);
        assertEquals(2, actualQuestions.size());
        assertEquals("Test question?", actualQuestions.get(0).getQuestionText());
        assertEquals(QuestionType.MULTIPLE_CHOICE, actualQuestions.get(0).getType());
        assertEquals(2, actualQuestions.get(0).getOptions().size());

        verify(questionDao, times(1)).loadQuestions();
    }

    @Test
    public void testDisplayQuestions() {
        // Given
        List<Question> questions = Arrays.asList(
                new Question("First question?", QuestionType.MULTIPLE_CHOICE,
                        Arrays.asList("A", "B", "C")),
                new Question("Second question?", QuestionType.FREE_ANSWER, null)
        );

        when(questionDao.loadQuestions()).thenReturn(questions);

        // When
        questionService.displayQuestions();

        // Then
        String output = outputStream.toString();
        assertTrue(output.contains("=== Quiz Questions ==="));
        assertTrue(output.contains("Question 1:"));
        assertTrue(output.contains("First question?"));
        assertTrue(output.contains("MULTIPLE_CHOICE"));
        assertTrue(output.contains("a) A"));
        assertTrue(output.contains("b) B"));
        assertTrue(output.contains("c) C"));
        assertTrue(output.contains("Question 2:"));
        assertTrue(output.contains("Second question?"));
        assertTrue(output.contains("FREE_ANSWER"));
        assertTrue(output.contains("(Free answer expected)"));

        verify(questionDao, times(1)).loadQuestions();
    }
}
