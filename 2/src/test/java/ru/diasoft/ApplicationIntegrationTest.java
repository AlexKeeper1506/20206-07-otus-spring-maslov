package ru.diasoft;

import ru.diasoft.config.TestConfig;
import ru.diasoft.model.Question;
import ru.diasoft.model.Student;
import ru.diasoft.service.QuestionService;
import ru.diasoft.service.TestingService;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;

@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(classes = TestConfig.class)
public class ApplicationIntegrationTest {

    @Autowired
    private QuestionService questionService;

    @Autowired
    private TestingService testingService;

    @Test
    public void testFullApplicationFlow() {
        // Test question loading
        List<Question> questions = questionService.getAllQuestions();
        assertNotNull(questions);
        assertEquals(3, questions.size());

        // Test student info
        Student student = testingService.getStudentInfo();
        assertNotNull(student);
        assertEquals("John", student.getFirstName());
        assertEquals("Doe", student.getLastName());

        // Test scoring
        Map<Integer, String> answers = new HashMap<>();
        answers.put(0, "Paris");
        answers.put(1, "4");
        answers.put(2, "Jupiter");

        int score = testingService.calculateScore(questions, answers);
        assertEquals(3, score);

        // Test passing
        assertTrue(testingService.isPassed(score, questions.size()));
    }

    @Test
    public void testFullApplicationFlowWithFailures() {
        List<Question> questions = questionService.getAllQuestions();

        Map<Integer, String> wrongAnswers = new HashMap<>();
        wrongAnswers.put(0, "London");
        wrongAnswers.put(1, "5");
        wrongAnswers.put(2, "Mars");
        wrongAnswers.put(3, "Python");
        wrongAnswers.put(4, "Wrong answer");

        int score = testingService.calculateScore(questions, wrongAnswers);
        assertEquals(0, score);
        assertFalse(testingService.isPassed(score, questions.size()));
    }
}
