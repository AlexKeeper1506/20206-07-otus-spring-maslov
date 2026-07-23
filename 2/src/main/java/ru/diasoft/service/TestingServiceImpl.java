package ru.diasoft.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import ru.diasoft.io.InputService;
import ru.diasoft.model.Question;
import ru.diasoft.model.QuestionType;
import ru.diasoft.model.Student;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class TestingServiceImpl implements TestingService {

    private final QuestionService questionService;
    private final InputService inputService;
    private final int passingScore;

    public TestingServiceImpl(
            QuestionService questionService,
            InputService inputService,
            @Value("${passing.score}") int passingScore
    ) {
        this.questionService = questionService;
        this.inputService = inputService;
        this.passingScore = passingScore;
    }

    @Override
    public void startTesting() {
        System.out.println("=== Student Testing System ===\n");

        Student student = getStudentInfo();
        List<Question> questions = questionService.getAllQuestions();

        if (questions.isEmpty()) {
            System.out.println("No questions available for testing.");
            return;
        }

        Map<Integer, String> studentAnswers = new HashMap<>();
        System.out.println("\nPlease answer the following questions:");

        for (int i = 0; i < questions.size(); i++) {
            Question question = questions.get(i);
            questionService.displayQuestion(i + 1, question);

            String answer = getStudentAnswer(question);
            studentAnswers.put(i, answer);
        }

        displayResult(student, questions, studentAnswers);
    }

    @Override
    public Student getStudentInfo() {
        System.out.print("Enter your first name: ");
        String firstName = inputService.readLine();

        System.out.print("Enter your last name: ");
        String lastName = inputService.readLine();

        return new Student(firstName, lastName);
    }

    private String getStudentAnswer(Question question) {
        if (question.getType() == QuestionType.MULTIPLE_CHOICE) {
            System.out.print("Your answer (enter the letter): ");
            String letterAnswer = inputService.readLine().trim().toLowerCase();

            if (
                    !letterAnswer.isEmpty() && letterAnswer.charAt(0) >= 'a'
                    && letterAnswer.charAt(0) < 'a' + question.getOptions().size()
            ) {
                int index = letterAnswer.charAt(0) - 'a';
                return question.getOptions().get(index);
            }

            return letterAnswer;
        } else {
            System.out.print("Your answer: ");
            return inputService.readLine().trim();
        }
    }

    @Override
    public void displayResult(Student student, List<Question> questions, Map<Integer, String> studentAnswers) {
        int score = calculateScore(questions, studentAnswers);
        int totalQuestions = questions.size();
        boolean passed = isPassed(score, totalQuestions);

        System.out.println("\n=== Test Results ===");
        System.out.println("Student: " + student.getFullName());
        System.out.println("Score: " + score + "/" + totalQuestions);
        System.out.println("Passing score: " + passingScore + "/" + totalQuestions);
        System.out.println("Result: " + (passed ? "PASSED" : "FAILED"));

        System.out.println("\nDetailed Results:");
        for (int i = 0; i < questions.size(); i++) {
            Question question = questions.get(i);
            String studentAnswer = studentAnswers.get(i);
            boolean correct = question.isCorrectAnswer(studentAnswer);

            System.out.println("\nQuestion " + (i + 1) + ": " + question.getQuestionText());
            System.out.println("Your answer: " + studentAnswer);
            System.out.println("Correct answer: " + question.getCorrectAnswer());
            System.out.println("Status: " + (correct ? "CORRECT" : "INCORRECT"));
        }
    }

    @Override
    public int calculateScore(List<Question> questions, Map<Integer, String> studentAnswers) {
        if (studentAnswers == null) {
            return 0;
        }

        int score = 0;
        for (int i = 0; i < questions.size(); i++) {
            Question question = questions.get(i);
            String studentAnswer = studentAnswers.get(i);
            if (question.isCorrectAnswer(studentAnswer)) {
                score++;
            }
        }

        return score;
    }

    @Override
    public boolean isPassed(int score, int totalQuestions) {
        if (totalQuestions == 0) {
            return false;
        }

        return score >= passingScore;
    }
}
