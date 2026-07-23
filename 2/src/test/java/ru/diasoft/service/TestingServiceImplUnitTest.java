package ru.diasoft.service;

import ru.diasoft.io.InputService;
import ru.diasoft.model.Question;
import ru.diasoft.model.QuestionType;
import ru.diasoft.model.Student;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.*;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.class)
public class TestingServiceImplUnitTest {

    @Mock
    private QuestionService questionService;

    @Mock
    private InputService inputService;

    private TestingServiceImpl testingService;
    private List<Question> questions;

    @Before
    public void setUp() {
        testingService = new TestingServiceImpl(questionService, inputService, 3);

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
    public void testGetStudentInfo() {
        when(inputService.readLine())
                .thenReturn("John")
                .thenReturn("Doe");

        Student student = testingService.getStudentInfo();

        assertNotNull(student);
        assertEquals("John", student.getFirstName());
        assertEquals("Doe", student.getLastName());
        assertEquals("John Doe", student.getFullName());

        verify(inputService, times(2)).readLine();
    }

    @Test
    public void testCalculateScoreAllCorrect() {
        Map<Integer, String> answers = new HashMap<>();
        answers.put(0, "Paris");
        answers.put(1, "4");
        answers.put(2, "Jupiter");
        answers.put(3, "Java");
        answers.put(4, "Object-oriented programming");

        int score = testingService.calculateScore(questions, answers);

        assertEquals(5, score);
    }

    @Test
    public void testCalculateScoreAllIncorrect() {
        Map<Integer, String> answers = new HashMap<>();
        answers.put(0, "London");
        answers.put(1, "3");
        answers.put(2, "Mars");
        answers.put(3, "Python");
        answers.put(4, "Wrong answer");

        int score = testingService.calculateScore(questions, answers);

        assertEquals(0, score);
    }

    @Test
    public void testCalculateScorePartialCorrect() {
        Map<Integer, String> answers = new HashMap<>();
        answers.put(0, "Paris");
        answers.put(1, "4");
        answers.put(2, "Mars"); // wrong
        answers.put(3, "Java");
        answers.put(4, "Wrong answer"); // wrong

        int score = testingService.calculateScore(questions, answers);

        assertEquals(3, score);
    }

    @Test
    public void testCalculateScoreCaseInsensitive() {
        Map<Integer, String> answers = new HashMap<>();
        answers.put(0, "PARIS");
        answers.put(1, "4");
        answers.put(2, "jupiter");

        int score = testingService.calculateScore(
                questions.subList(0, 3), answers);

        assertEquals(3, score);
    }

    @Test
    public void testCalculateScoreEmptyAnswers() {
        Map<Integer, String> answers = new HashMap<>();

        int score = testingService.calculateScore(questions, answers);

        assertEquals(0, score);
    }

    @Test
    public void testCalculateScoreNullAnswers() {
        int score = testingService.calculateScore(questions, null);
        assertEquals(0, score); // Should handle null gracefully
    }

    @Test
    public void testCalculateScoreWithMissingAnswers() {
        Map<Integer, String> answers = new HashMap<>();
        answers.put(0, "Paris");
        answers.put(1, "4");
        // Missing answers for questions 2, 3, 4

        int score = testingService.calculateScore(questions, answers);

        assertEquals(2, score);
    }

    @Test
    public void testIsPassedSuccess() {
        assertTrue(testingService.isPassed(5, 5));
        assertTrue(testingService.isPassed(4, 5));
        assertTrue(testingService.isPassed(3, 5));
    }

    @Test
    public void testIsPassedFailure() {
        assertFalse(testingService.isPassed(2, 5));
        assertFalse(testingService.isPassed(1, 5));
        assertFalse(testingService.isPassed(0, 5));
    }

    @Test
    public void testIsPassedEdgeCases() {
        // Normal edge cases
        assertTrue(testingService.isPassed(3, 3));   // Exactly at passing score - should pass
        assertFalse(testingService.isPassed(2, 3));  // Below passing score - should fail
        // Zero total questions cases
        assertFalse(testingService.isPassed(0, 0));   // No questions - can't pass (changed from assertTrue)
    }

    @Test
    public void testDisplayResult() {
        Student student = new Student("John", "Doe");
        Map<Integer, String> answers = new HashMap<>();
        answers.put(0, "Paris");
        answers.put(1, "3"); // wrong

        // Should not throw exception
        testingService.displayResult(student, questions.subList(0, 2), answers);
    }

    @Test
    public void testDisplayResultAllCorrect() {
        Student student = new Student("Jane", "Smith");
        Map<Integer, String> answers = new HashMap<>();
        answers.put(0, "Paris");
        answers.put(1, "4");

        // Should not throw exception
        testingService.displayResult(student, questions.subList(0, 2), answers);
    }

    @Test
    public void testStartTestingNoQuestions() {
        when(questionService.getAllQuestions()).thenReturn(Collections.emptyList());
        when(inputService.readLine()).thenReturn("John", "Doe");

        testingService.startTesting();

        verify(questionService, times(1)).getAllQuestions();
        verify(inputService, times(2)).readLine();
    }

    @Test
    public void testConstructorWithDifferentPassingScores() {
        TestingServiceImpl strictService = new TestingServiceImpl(
                questionService, inputService, 5);
        assertFalse(strictService.isPassed(4, 5));
        assertTrue(strictService.isPassed(5, 5));

        TestingServiceImpl lenientService = new TestingServiceImpl(
                questionService, inputService, 1);
        assertTrue(lenientService.isPassed(1, 5));
        assertFalse(lenientService.isPassed(0, 5));
    }
}
