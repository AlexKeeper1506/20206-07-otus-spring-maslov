package ru.diasoft.service;

import ru.diasoft.dao.QuestionDao;
import ru.diasoft.io.IOService;
import ru.diasoft.model.Question;
import ru.diasoft.model.QuestionType;
import ru.diasoft.model.Student;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.MessageSource;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class EvaluatingServiceImpl implements EvaluatingService {

    private final QuestionDao questionDao;
    private final IOService ioService;
    private final MessageSource messageSource;
    private final Locale locale;
    private final int passingScore;

    public EvaluatingServiceImpl(
            QuestionDao questionDao,
            IOService ioService,
            MessageSource messageSource,
            Locale locale,
            @Value("${app.testing.passing-score}") int passingScore
    ) {
        this.questionDao = questionDao;
        this.ioService = ioService;
        this.messageSource = messageSource;
        this.locale = locale;
        this.passingScore = passingScore;
    }

    @Override
    public void startTesting() {
        ioService.println(messageSource.getMessage("testing.welcome", null, locale));
        ioService.println("");

        Student student = getStudentInfo();
        List<Question> questions = questionDao.loadQuestions();
        if (questions == null || questions.isEmpty()) {
            ioService.println(messageSource.getMessage("testing.no.questions", null, locale));
            return;
        }

        ioService.println(messageSource.getMessage("testing.start", null, locale));

        Map<Integer, String> studentAnswers = new HashMap<>();
        for (int i = 0; i < questions.size(); i++) {
            Question question = questions.get(i);
            String questionNumber = messageSource.getMessage(
                    "question.number",
                    new Object[]{i + 1},
                    locale
            );
            ioService.println(questionNumber + ": " + question.getQuestionText());

            List<String> options = question.getOptions();
            if (question.getType() == QuestionType.MULTIPLE_CHOICE && !options.isEmpty()) {
                for (int j = 0; j < options.size(); j++) {
                    ioService.println("  " + (char)('a' + j) + ") " + options.get(j));
                }
            }

            String answer = getStudentAnswer(question);
            studentAnswers.put(i, answer);
        }

        displayResult(student, questions, studentAnswers);
    }

    @Override
    public int calculateScore(List<Question> questions, Map<Integer, String> studentAnswers) {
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

    private Student getStudentInfo() {
        ioService.print(messageSource.getMessage("student.first.name", null, locale) + ": ");
        String firstName = ioService.readLine();

        ioService.print(messageSource.getMessage("student.last.name", null, locale) + ": ");
        String lastName = ioService.readLine();

        return new Student(firstName, lastName);
    }

    private String getStudentAnswer(Question question) {
        if (question.getType() == QuestionType.MULTIPLE_CHOICE) {
            ioService.print(messageSource.getMessage("testing.enter.letter", null, locale) + ": ");
            String letterAnswer = ioService.readLine().trim().toLowerCase();

            List<String> options = question.getOptions();
            if (!letterAnswer.isEmpty() && !options.isEmpty()
                    && letterAnswer.charAt(0) >= 'a'
                    && letterAnswer.charAt(0) < 'a' + options.size()
            ) {
                int index = letterAnswer.charAt(0) - 'a';
                return options.get(index);
            }

            return letterAnswer;
        } else {
            ioService.print(messageSource.getMessage("testing.enter.answer", null, locale) + ": ");
            return ioService.readLine().trim();
        }
    }

    private void displayResult(
            Student student,
            List<Question> questions,
            Map<Integer, String> studentAnswers
    ) {
        int score = calculateScore(questions, studentAnswers);
        int totalQuestions = questions.size();
        boolean passed = isPassed(score, totalQuestions);

        displayHeader(student, score, totalQuestions, passed);
        displayDetailedResults(questions, studentAnswers);
    }

    private void displayHeader(Student student, int score, int totalQuestions, boolean passed) {
        ioService.println("");
        ioService.println(messageSource.getMessage("testing.results", null, locale));
        displayStudentInfo(student);
        displayScoreInfo(score, totalQuestions);
        displayPassingScoreInfo();
        displayResultStatus(passed);
        ioService.println("");
    }

    private void displayStudentInfo(Student student) {
        ioService.println(
                messageSource.getMessage(
                        "testing.student",
                        new Object[]{student.getFullName()},
                        locale
                )
        );
    }

    private void displayScoreInfo(int score, int totalQuestions) {
        ioService.println(
                messageSource.getMessage(
                        "testing.score",
                        new Object[]{score, totalQuestions},
                        locale
                )
        );
    }

    private void displayPassingScoreInfo() {
        ioService.println(
                messageSource.getMessage(
                        "testing.passing.score",
                        new Object[]{passingScore},
                        locale
                )
        );
    }

    private void displayResultStatus(boolean passed) {
        String resultKey = passed ? "testing.passed" : "testing.failed";
        ioService.println(
                messageSource.getMessage(
                        "testing.result",
                        new Object[]{messageSource.getMessage(resultKey, null, locale)},
                        locale
                )
        );
    }

    private void displayDetailedResults(List<Question> questions, Map<Integer, String> studentAnswers) {
        ioService.println(messageSource.getMessage("testing.details", null, locale));

        for (int i = 0; i < questions.size(); i++) {
            displayQuestionResult(i, questions.get(i), studentAnswers);
        }
    }

    private void displayQuestionResult(int index, Question question, Map<Integer, String> studentAnswers) {
        String studentAnswer = getStudentAnswer(index, studentAnswers);
        boolean correct = question.isCorrectAnswer(studentAnswer);

        ioService.println("");
        displayQuestionText(index, question);
        displayStudentAnswer(studentAnswer);
        displayCorrectAnswer(question);
        displayCorrectnessStatus(correct);
    }

    private String getStudentAnswer(int index, Map<Integer, String> studentAnswers) {
        if (studentAnswers == null) {
            return messageSource.getMessage("testing.no.answer", null, locale);
        }
        String answer = studentAnswers.get(index);
        return answer != null ? answer : messageSource.getMessage("testing.no.answer", null, locale);
    }

    private void displayQuestionText(int index, Question question) {
        ioService.println(
                messageSource.getMessage(
                        "testing.question.number",
                        new Object[]{index + 1},
                        locale
                ) + ": " + question.getQuestionText()
        );
    }

    private void displayStudentAnswer(String studentAnswer) {
        ioService.println(
                messageSource.getMessage(
                        "testing.your.answer",
                        new Object[]{studentAnswer},
                        locale
                )
        );
    }

    private void displayCorrectAnswer(Question question) {
        ioService.println(
                messageSource.getMessage(
                        "testing.correct.answer",
                        new Object[]{question.getCorrectAnswer()},
                        locale
                )
        );
    }

    private void displayCorrectnessStatus(boolean correct) {
        String statusKey = correct ? "testing.correct" : "testing.incorrect";
        ioService.println(
                messageSource.getMessage(
                        "testing.status",
                        new Object[]{messageSource.getMessage(statusKey, null, locale)},
                        locale
                )
        );
    }

    private boolean isPassed(int score, int totalQuestions) {
        if (totalQuestions <= 0) {
            return false;
        }

        return score >= passingScore;
    }
}
