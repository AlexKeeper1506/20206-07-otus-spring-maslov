package ru.diasoft.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.MessageSource;
import org.springframework.stereotype.Service;
import ru.diasoft.dao.QuestionDao;
import ru.diasoft.io.IOService;
import ru.diasoft.model.Question;
import ru.diasoft.model.QuestionType;
import ru.diasoft.model.Student;

import java.util.*;

@Service
public class TestingServiceImpl implements TestingService {

    private final QuestionDao questionDao;
    private final IOService ioService;
    private final MessageSource messageSource;
    private int passingScore;
    private final Locale locale;

    public TestingServiceImpl(
            QuestionDao questionDao,
            IOService ioService,
            MessageSource messageSource,
            @Value("${app.testing.passing-score}") int passingScore
    ) {
        this.questionDao = questionDao;
        this.ioService = ioService;
        this.messageSource = messageSource;
        this.passingScore = passingScore;
        this.locale = Locale.ENGLISH;
    }

    @Override
    public void startTesting() {
        ioService.println("=== Student Testing System ===\n");

        ioService.print("Enter your first name: ");
        String firstName = ioService.readLine();

        ioService.print("Enter your last name: ");
        String lastName = ioService.readLine();

        Student student = new Student(firstName, lastName);
        String result = startTestingWithStudent(student);
        ioService.println(result);
    }

    @Override
    public String startTestingWithStudent(Student student) {
        StringBuilder result = new StringBuilder();
        List<Question> questions = questionDao.loadQuestions();

        if (questions == null || questions.isEmpty()) {
            return "No questions available for testing.";
        }

        result.append("\nPlease answer the following questions:\n");
        Map<Integer, String> studentAnswers = new HashMap<>();
        for (int i = 0; i < questions.size(); i++) {
            Question question = questions.get(i);
            result.append("\nQuestion ")
                    .append(i + 1)
                    .append(": ")
                    .append(question.getQuestionText())
                    .append("\n");

            if (question.getType() == QuestionType.MULTIPLE_CHOICE && question.getOptions() != null) {
                for (int j = 0; j < question.getOptions().size(); j++) {
                    result.append("  ")
                            .append((char)('a' + j))
                            .append(") ")
                            .append(question.getOptions().get(j))
                            .append("\n");
                }
            }

            ioService.print("Question " + (i + 1) + ": " + question.getQuestionText() + "\n");
            if (question.getType() == QuestionType.MULTIPLE_CHOICE && question.getOptions() != null) {
                for (int j = 0; j < question.getOptions().size(); j++) {
                    ioService.println("  " + (char)('a' + j) + ") " + question.getOptions().get(j));
                }
            }

            String answer = getStudentAnswer(question);
            studentAnswers.put(i, answer);
        }

        int score = calculateScore(questions, studentAnswers);
        int totalQuestions = questions.size();
        boolean passed = isPassed(score, totalQuestions);

        result.append("\n=== Test Results ===\n");
        result.append("Student: ").append(student.getFullName()).append("\n");
        result.append("Score: ").append(score).append("/").append(totalQuestions).append("\n");
        result.append("Passing score: ").append(passingScore).append("\n");
        result.append("Result: ").append(passed ? "PASSED" : "FAILED").append("\n");

        return result.toString();
    }

    private String getStudentAnswer(Question question) {
        if (question.getType() == QuestionType.MULTIPLE_CHOICE) {
            ioService.print("Your answer (enter the letter): ");
            String letterAnswer = ioService.readLine().trim().toLowerCase();

            if (!letterAnswer.isEmpty()
                    && question.getOptions() != null &&
                    letterAnswer.charAt(0) >= 'a' &&
                    letterAnswer.charAt(0) < 'a' + question.getOptions().size()
            ) {
                int index = letterAnswer.charAt(0) - 'a';
                return question.getOptions().get(index);
            }

            return letterAnswer;
        } else {
            ioService.print("Your answer: ");
            return ioService.readLine().trim();
        }
    }

    private int calculateScore(List<Question> questions, Map<Integer, String> studentAnswers) {
        if (questions == null || studentAnswers == null) {
            return 0;
        }

        int score = 0;
        for (int i = 0; i < questions.size(); i++) {
            Question question = questions.get(i);
            if (question != null) {
                String studentAnswer = studentAnswers.get(i);
                if (question.isCorrectAnswer(studentAnswer)) {
                    score++;
                }
            }
        }

        return score;
    }

    private boolean isPassed(int score, int totalQuestions) {
        if (totalQuestions <= 0) {
            return false;
        }

        return score >= passingScore;
    }

    @Override
    public void setPassingScore(int passingScore) {
        this.passingScore = passingScore;
    }

    @Override
    public int getPassingScore() {
        return passingScore;
    }
}