package ru.diasoft.service;

import ru.diasoft.config.TestAppConfig;
import ru.diasoft.model.Question;
import ru.diasoft.model.QuestionType;
import ru.diasoft.model.Student;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;

@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(classes = TestAppConfig.class)
public class TestingServiceImplTest {

    @Autowired
    private TestingService testingService;

    @Autowired
    private QuestionService questionService;

    private List<Question> questions;
    private Map<Integer, String> answers;

    @Before
    public void setUp() {
        questions = questionService.getAllQuestions();
        answers = new HashMap<>();
        answers.put(0, "Paris");
        answers.put(1, "4");
        answers.put(2, "Jupiter");
    }

    @Test
    public void testCalculateScore() {
        int score = testingService.calculateScore(questions, answers);
        assertEquals(3, score);
    }

    @Test
    public void testCalculateScoreWithWrongAnswers() {
        Map<Integer, String> wrongAnswers = new HashMap<>();
        wrongAnswers.put(0, "London");
        wrongAnswers.put(1, "3");
        wrongAnswers.put(2, "Mars");

        int score = testingService.calculateScore(questions, wrongAnswers);
        assertEquals(0, score);
    }

    @Test
    public void testCalculateScorePartialCorrect() {
        Map<Integer, String> partialAnswers = new HashMap<>();
        partialAnswers.put(0, "Paris");
        partialAnswers.put(1, "3");  // wrong
        partialAnswers.put(2, "Jupiter");

        int score = testingService.calculateScore(questions, partialAnswers);
        assertEquals(2, score);
    }

    @Test
    public void testIsPassed() {
        assertTrue(testingService.isPassed(3, 3));
        assertTrue(testingService.isPassed(4, 5));
        assertFalse(testingService.isPassed(2, 5));
        assertFalse(testingService.isPassed(1, 3));
    }

    @Test
    public void testStudentCreation() {
        Student student = new Student("John", "Doe");
        assertEquals("John", student.getFirstName());
        assertEquals("Doe", student.getLastName());
        assertEquals("John Doe", student.getFullName());
    }

    @Test
    public void testQuestionAnswerValidation() {
        Question question = new Question(
                "Test question?",
                QuestionType.MULTIPLE_CHOICE,
                Arrays.asList("Option A", "Option B"),
                "Option A"
        );

        assertTrue(question.isCorrectAnswer("Option A"));
        assertTrue(question.isCorrectAnswer("option a"));
        assertFalse(question.isCorrectAnswer("Option B"));
        assertFalse(question.isCorrectAnswer(null));
    }
}
