package ru.diasoft.dao;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import ru.diasoft.model.Question;
import ru.diasoft.model.QuestionType;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class QuestionDaoImplTest {

    private QuestionDaoImpl questionDao;
    private Resource validResource;

    @BeforeEach
    void setUp() {
        validResource = new ClassPathResource("questions/questions.csv");
    }

    @Test
    void testLoadQuestionsSuccess() {
        questionDao = new QuestionDaoImpl(validResource);
        List<Question> questions = questionDao.loadQuestions();

        assertNotNull(questions);
        assertEquals(5, questions.size());
    }

    @Test
    void testLoadQuestionsContent() {
        questionDao = new QuestionDaoImpl(validResource);
        List<Question> questions = questionDao.loadQuestions();

        Question firstQuestion = questions.get(0);
        assertEquals("What is the capital of France?", firstQuestion.getQuestionText());
        assertEquals(QuestionType.MULTIPLE_CHOICE, firstQuestion.getType());
        assertEquals(4, firstQuestion.getOptions().size());
        assertEquals("Paris", firstQuestion.getCorrectAnswer());
    }

    @Test
    void testLoadQuestionsCorrectAnswers() {
        questionDao = new QuestionDaoImpl(validResource);
        List<Question> questions = questionDao.loadQuestions();

        assertTrue(questions.get(0).isCorrectAnswer("Paris"));
        assertTrue(questions.get(1).isCorrectAnswer("4"));
        assertTrue(questions.get(2).isCorrectAnswer("Jupiter"));
        assertTrue(questions.get(3).isCorrectAnswer("Java"));
        assertTrue(questions.get(4).isCorrectAnswer("Object-oriented programming"));
    }

    @Test
    void testLoadQuestionsWithNullResource() {
        assertThrows(IllegalArgumentException.class, () -> {
            new QuestionDaoImpl(null);
        });
    }
}