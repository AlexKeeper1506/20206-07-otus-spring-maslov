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
import ru.diasoft.model.Student;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TestingServiceImplTest {

    @Mock
    private QuestionDao questionDao;

    @Mock
    private IOService ioService;

    @Mock
    private MessageSource messageSource;

    private TestingServiceImpl testingService;
    private List<Question> questions;
    private Student student;

    @BeforeEach
    void setUp() {
        testingService = new TestingServiceImpl(questionDao, ioService, messageSource, 3);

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

        student = new Student("John", "Doe");
    }

    @Test
    void testStartTestingWithStudent() {
        when(questionDao.loadQuestions()).thenReturn(questions);
        when(ioService.readLine())
                .thenReturn("a")  // Paris
                .thenReturn("b")  // 4
                .thenReturn("a")  // Jupiter
                .thenReturn("a")  // Java
                .thenReturn("Object-oriented programming");

        String result = testingService.startTestingWithStudent(student);

        assertNotNull(result);
        assertTrue(result.contains("Student: John Doe"));
        assertTrue(result.contains("Score: 5/5"));
        assertTrue(result.contains("PASSED"));

        verify(questionDao, times(1)).loadQuestions();
        verify(ioService, times(5)).readLine();
    }

    @Test
    void testStartTestingWithStudentAllWrong() {
        when(questionDao.loadQuestions()).thenReturn(questions);
        when(ioService.readLine())
                .thenReturn("b")  // London
                .thenReturn("a")  // 3
                .thenReturn("b")  // Saturn
                .thenReturn("b")  // Python
                .thenReturn("Wrong");

        String result = testingService.startTestingWithStudent(student);

        assertNotNull(result);
        assertTrue(result.contains("Score: 0/5"));
        assertTrue(result.contains("FAILED"));
    }

    @Test
    void testSetAndGetPassingScore() {
        testingService.setPassingScore(4);
        assertEquals(4, testingService.getPassingScore());

        testingService.setPassingScore(5);
        assertEquals(5, testingService.getPassingScore());
    }

    @Test
    void testStartTestingWithEmptyQuestions() {
        when(questionDao.loadQuestions()).thenReturn(Collections.emptyList());

        String result = testingService.startTestingWithStudent(student);

        assertEquals("No questions available for testing.", result);
    }

    @Test
    void testStartTestingWithNullQuestions() {
        when(questionDao.loadQuestions()).thenReturn(null);

        String result = testingService.startTestingWithStudent(student);

        assertEquals("No questions available for testing.", result);
    }
}