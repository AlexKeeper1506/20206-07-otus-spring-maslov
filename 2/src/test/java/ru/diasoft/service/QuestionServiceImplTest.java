package ru.diasoft.service;

import ru.diasoft.config.TestAppConfig;
import ru.diasoft.model.Question;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

import java.util.List;

import static org.junit.Assert.*;

@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(classes = TestAppConfig.class)
public class QuestionServiceImplTest {

    @Autowired
    private QuestionService questionService;

    @Test
    public void testGetAllQuestions() {
        List<Question> questions = questionService.getAllQuestions();
        assertNotNull(questions);
        assertEquals(3, questions.size());
        assertEquals("What is the capital of France?", questions.get(0).getQuestionText());
        assertNotNull(questions.get(0).getOptions());
        assertTrue(questions.get(0).getOptions().size() > 0);
    }

    @Test
    public void testQuestionProperties() {
        List<Question> questions = questionService.getAllQuestions();
        Question firstQuestion = questions.get(0);

        assertNotNull(firstQuestion.getCorrectAnswer());
        assertEquals("Paris", firstQuestion.getCorrectAnswer());
        assertTrue(firstQuestion.isCorrectAnswer("Paris"));
        assertFalse(firstQuestion.isCorrectAnswer("London"));
    }
}
