package ru.diasoft.model;

import org.junit.Before;
import org.junit.Test;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import static org.junit.Assert.*;

public class QuestionTest {

    private Question multipleChoiceQuestion;
    private Question freeAnswerQuestion;
    private List<String> options;

    @Before
    public void setUp() {
        options = Arrays.asList("Paris", "London", "Berlin", "Madrid");
        multipleChoiceQuestion = new Question(
                "What is the capital of France?",
                QuestionType.MULTIPLE_CHOICE,
                options,
                "Paris"
        );

        freeAnswerQuestion = new Question(
                "Explain OOP",
                QuestionType.FREE_ANSWER,
                null,
                "Object-oriented programming"
        );
    }

    @Test
    public void testQuestionCreation() {
        assertNotNull(multipleChoiceQuestion);
        assertEquals("What is the capital of France?", multipleChoiceQuestion.getQuestionText());
        assertEquals(QuestionType.MULTIPLE_CHOICE, multipleChoiceQuestion.getType());
        assertEquals(4, multipleChoiceQuestion.getOptions().size());
        assertEquals("Paris", multipleChoiceQuestion.getCorrectAnswer());
    }

    @Test
    public void testIsCorrectAnswerExactMatch() {
        assertTrue(multipleChoiceQuestion.isCorrectAnswer("Paris"));
    }

    @Test
    public void testIsCorrectAnswerCaseInsensitive() {
        assertTrue(multipleChoiceQuestion.isCorrectAnswer("PARIS"));
        assertTrue(multipleChoiceQuestion.isCorrectAnswer("paris"));
        assertTrue(multipleChoiceQuestion.isCorrectAnswer("PaRiS"));
    }

    @Test
    public void testIsCorrectAnswerWithWhitespace() {
        assertTrue(multipleChoiceQuestion.isCorrectAnswer(" Paris "));
        assertTrue(multipleChoiceQuestion.isCorrectAnswer("Paris "));
    }

    @Test
    public void testIsIncorrectAnswer() {
        assertFalse(multipleChoiceQuestion.isCorrectAnswer("London"));
        assertFalse(multipleChoiceQuestion.isCorrectAnswer("Berlin"));
    }

    @Test
    public void testIsCorrectAnswerNullSafety() {
        assertFalse(multipleChoiceQuestion.isCorrectAnswer(null));
    }

    @Test
    public void testIsCorrectAnswerEmptyString() {
        assertFalse(multipleChoiceQuestion.isCorrectAnswer(""));
    }

    @Test
    public void testFreeAnswerQuestion() {
        assertTrue(freeAnswerQuestion.isCorrectAnswer("Object-oriented programming"));
        assertTrue(freeAnswerQuestion.isCorrectAnswer("object-oriented programming"));
        assertTrue(freeAnswerQuestion.isCorrectAnswer("OBJECT-ORIENTED PROGRAMMING"));
        assertFalse(freeAnswerQuestion.isCorrectAnswer("functional programming"));
    }

    @Test
    public void testSetQuestionText() {
        multipleChoiceQuestion.setQuestionText("New question?");
        assertEquals("New question?", multipleChoiceQuestion.getQuestionText());
    }

    @Test
    public void testSetOptions() {
        List<String> newOptions = Arrays.asList("A", "B", "C");
        multipleChoiceQuestion.setOptions(newOptions);
        assertEquals(3, multipleChoiceQuestion.getOptions().size());
    }

    @Test
    public void testSetCorrectAnswer() {
        multipleChoiceQuestion.setCorrectAnswer("Berlin");
        assertEquals("Berlin", multipleChoiceQuestion.getCorrectAnswer());
        assertTrue(multipleChoiceQuestion.isCorrectAnswer("Berlin"));
    }

    @Test
    public void testToStringMultipleChoice() {
        String questionString = multipleChoiceQuestion.toString();
        assertTrue(questionString.contains("What is the capital of France?"));
        assertTrue(questionString.contains("a) Paris"));
        assertTrue(questionString.contains("b) London"));
        assertTrue(questionString.contains("c) Berlin"));
        assertTrue(questionString.contains("d) Madrid"));
    }

    @Test
    public void testToStringFreeAnswer() {
        String questionString = freeAnswerQuestion.toString();
        assertTrue(questionString.contains("Explain OOP"));
        assertFalse(questionString.contains("a)"));
    }

    @Test
    public void testEmptyConstructor() {
        Question emptyQuestion = new Question();
        assertNull(emptyQuestion.getQuestionText());
        assertNull(emptyQuestion.getType());
        assertTrue(emptyQuestion.getOptions().isEmpty());
        assertNull(emptyQuestion.getCorrectAnswer());
        assertFalse(emptyQuestion.isCorrectAnswer("anything"));
    }

    @Test
    public void testQuestionWithNullOptions() {
        Question question = new Question(
                "Test?",
                QuestionType.MULTIPLE_CHOICE,
                null,
                "answer"
        );
        assertTrue(question.getOptions().isEmpty());
        assertTrue(question.isCorrectAnswer("answer"));
    }

    @Test
    public void testQuestionWithEmptyOptions() {
        Question question = new Question(
                "Test?",
                QuestionType.FREE_ANSWER,
                Collections.emptyList(),
                "answer"
        );
        assertNotNull(question.getOptions());
        assertTrue(question.getOptions().isEmpty());
    }
}
