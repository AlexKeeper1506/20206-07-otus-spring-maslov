package ru.diasoft.shell;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.shell.Availability;
import org.springframework.shell.standard.ShellComponent;
import org.springframework.shell.standard.ShellMethod;
import org.springframework.shell.standard.ShellMethodAvailability;
import org.springframework.shell.standard.ShellOption;
import ru.diasoft.model.Student;
import ru.diasoft.service.QuestionService;
import ru.diasoft.service.TestingService;

@ShellComponent
public class TestingCommands {

    private final TestingService testingService;
    private final QuestionService questionService;
    private Student currentStudent;
    private boolean testCompleted = false;
    private int lastScore = 0;

    @Autowired
    public TestingCommands(TestingService testingService, QuestionService questionService) {
        this.testingService = testingService;
        this.questionService = questionService;
    }

    @ShellMethod(value = "Register a new student for testing", key = {"register", "reg"})
    public String registerStudent(
            @ShellOption(value = {"-f", "--first-name"}, help = "Student first name") String firstName,
            @ShellOption(value = {"-l", "--last-name"}, help = "Student last name") String lastName
    ) {
        currentStudent = new Student(firstName, lastName);
        testCompleted = false;
        lastScore = 0;

        return String.format(
                "Student registered: %s %s. You can now start the test using 'start-test' command.",
                firstName,
                lastName
        );
    }

    @ShellMethod(value = "Start the test for registered student", key = {"start-test", "test"})
    @ShellMethodAvailability("isStudentRegistered")
    public String startTest() {
        String result = testingService.startTestingWithStudent(currentStudent);
        testCompleted = true;
        lastScore = extractScore(result);
        return result;
    }

    @ShellMethod(value = "Show questions without testing", key = {"show-questions", "questions"})
    public String showQuestions() {
        return questionService.getFormattedQuestions();
    }

    @ShellMethod(value = "Show last test result", key = {"last-result", "result"})
    @ShellMethodAvailability("isTestCompleted")
    public String showLastResult() {
        return String.format(
                "Student: %s %s\nLast score: %d",
                currentStudent.getFirstName(),
                currentStudent.getLastName(),
                lastScore
        );
    }

    @ShellMethod(value = "Start interactive registration and testing", key = {"quick-test", "quick"})
    public String quickTest() {
        testingService.startTesting();
        return "Test completed. Use 'last-result' to see your score.";
    }

    @ShellMethod(value = "Show help for testing commands", key = {"test-help", "help-test"})
    public String testHelp() {
        return "Available Testing Commands:\n" +
                "  register -f <firstName> -l <lastName>  - Register a student\n" +
                "  start-test                                - Start the test\n" +
                "  show-questions                            - Display all questions\n" +
                "  last-result                               - Show last test result\n" +
                "  quick-test                                - Quick interactive testing\n" +
                "  test-help                                 - Show this help message\n" +
                "  set-passing-score <score>                 - Set passing score\n" +
                "  show-config                               - Show current configuration";
    }

    @ShellMethod(value = "Set the passing score for tests", key = {"set-passing-score", "set-score"})
    public String setPassingScore(@ShellOption(value = {"-s", "--score"}, help = "Passing score (1-5)") int score) {
        if (score < 1 || score > 5) {
            return "Error: Passing score must be between 1 and 5";
        }

        testingService.setPassingScore(score);
        return String.format("Passing score set to: %d", score);
    }

    @ShellMethod(value = "Show current configuration", key = {"show-config", "config"})
    public String showConfig() {
        return String.format(
                "Current Configuration:\n" +
                        "Passing score: %d\n" +
                        "Questions file: questions.csv\n" +
                        "Registered student: %s",
                testingService.getPassingScore(),
                currentStudent != null ? currentStudent.getFullName() : "Not registered"
        );
    }

    public Availability isStudentRegistered() {
        return currentStudent != null ?
                Availability.available() :
                Availability.unavailable("You must register first. Use 'register -f <name> -l <surname>'");
    }

    public Availability isTestCompleted() {
        return testCompleted ?
                Availability.available() :
                Availability.unavailable("You must complete the test first. Use 'start-test' command");
    }

    private int extractScore(String result) {
        try {
            String[] lines = result.split("\n");
            for (String line : lines) {
                if (line.contains("Score:")) {
                    String scoreStr = line.substring(line.indexOf(":") + 1).trim().split("/")[0];
                    return Integer.parseInt(scoreStr);
                }
            }
        } catch (Exception e) {}

        return 0;
    }
}