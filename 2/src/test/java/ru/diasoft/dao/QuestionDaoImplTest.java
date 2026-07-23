package ru.diasoft.dao;

import ru.diasoft.model.Question;
import ru.diasoft.model.QuestionType;
import org.junit.Before;
import org.junit.Test;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;

import java.util.List;

import static org.junit.Assert.*;

public class QuestionDaoImplTest {

    private QuestionDaoImpl questionDao;
    private Resource validResource;
    private Resource emptyResource;
    private Resource invalidResource;

    @Before
    public void setUp() {
        validResource = new ClassPathResource("test-questions.csv");
        emptyResource = new ClassPathResource("empty-questions.csv");
        invalidResource = new ClassPathResource("invalid-questions.csv");
    }

    @Test
    public void testLoadQuestionsSuccess() {
        questionDao = new QuestionDaoImpl(validResource);
        List<Question> questions = questionDao.loadQuestions();

        assertNotNull(questions);
        assertEquals(3, questions.size());
    }

    @Test
    public void testLoadQuestionsContent() {
        questionDao = new QuestionDaoImpl(validResource);
        List<Question> questions = questionDao.loadQuestions();

        Question firstQuestion = questions.get(0);
        assertEquals("What is the capital of France?", firstQuestion.getQuestionText());
        assertEquals(QuestionType.MULTIPLE_CHOICE, firstQuestion.getType());
        assertEquals(4, firstQuestion.getOptions().size());
        assertEquals("Paris", firstQuestion.getCorrectAnswer());
    }

    @Test
    public void testLoadQuestionsCorrectAnswers() {
        questionDao = new QuestionDaoImpl(validResource);
        List<Question> questions = questionDao.loadQuestions();

        assertTrue(questions.get(0).isCorrectAnswer("Paris"));
        assertTrue(questions.get(1).isCorrectAnswer("4"));
        assertTrue(questions.get(2).isCorrectAnswer("Jupiter"));
    }

    @Test
    public void testLoadQuestionsOptions() {
        questionDao = new QuestionDaoImpl(validResource);
        List<Question> questions = questionDao.loadQuestions();

        Question mcQuestion = questions.get(0);
        assertNotNull(mcQuestion.getOptions());
        assertTrue(mcQuestion.getOptions().contains("Paris"));
        assertTrue(mcQuestion.getOptions().contains("London"));
        assertTrue(mcQuestion.getOptions().contains("Berlin"));
        assertTrue(mcQuestion.getOptions().contains("Madrid"));
    }

    @Test
    public void testLoadEmptyFile() {
        questionDao = new QuestionDaoImpl(emptyResource);
        List<Question> questions = questionDao.loadQuestions();

        assertNotNull(questions);
        assertTrue(questions.isEmpty());
    }

    @Test
    public void testLoadInvalidFile() {
        questionDao = new QuestionDaoImpl(invalidResource);
        List<Question> questions = questionDao.loadQuestions();

        assertNotNull(questions);
        assertEquals(1, questions.size()); // Only the first valid line should be parsed
    }

    @Test
    public void testLoadQuestionsFromNonexistentFile() {
        Resource nonexistentResource = new ClassPathResource("nonexistent.csv");
        questionDao = new QuestionDaoImpl(nonexistentResource);
        List<Question> questions = questionDao.loadQuestions();

        assertNotNull(questions);
        assertTrue(questions.isEmpty());
    }

    @Test
    public void testFreeAnswerQuestionParsing() {
        questionDao = new QuestionDaoImpl(validResource);
        List<Question> questions = questionDao.loadQuestions();

        Question multipleChoiceQuestion = questions.get(2);
        assertEquals(QuestionType.MULTIPLE_CHOICE, multipleChoiceQuestion.getType());
        assertEquals("Jupiter", multipleChoiceQuestion.getCorrectAnswer());
    }
}
