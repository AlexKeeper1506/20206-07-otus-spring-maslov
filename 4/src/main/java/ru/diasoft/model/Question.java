package ru.diasoft.model;

import java.util.ArrayList;
import java.util.List;

public class Question {

    private final String questionText;
    private final QuestionType type;
    private final List<String> options;
    private final String correctAnswer;

    public Question(String questionText, QuestionType type, List<String> options, String correctAnswer) {
        this.questionText = questionText;
        this.type = type;
        this.options = options != null ? new ArrayList<>(options) : new ArrayList<>();
        this.correctAnswer = correctAnswer;
    }

    public String getQuestionText() {
        return questionText;
    }

    public QuestionType getType() {
        return type;
    }

    public List<String> getOptions() {
        return new ArrayList<>(options);
    }

    public String getCorrectAnswer() {
        return correctAnswer;
    }

    public boolean isCorrectAnswer(String studentAnswer) {
        if (correctAnswer == null || studentAnswer == null) {
            return false;
        }

        return correctAnswer.trim().equalsIgnoreCase(studentAnswer.trim());
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(questionText).append("\n");

        if (type == QuestionType.MULTIPLE_CHOICE && !options.isEmpty()) {
            for (int i = 0; i < options.size(); i++) {
                sb.append("  ").append((char)('a' + i)).append(") ").append(options.get(i)).append("\n");
            }
        }

        return sb.toString();
    }
}
