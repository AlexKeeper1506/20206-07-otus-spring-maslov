package ru.diasoft.model;

import java.util.ArrayList;
import java.util.List;

public class Question {

    private String questionText;
    private QuestionType type;
    private List<String> options;
    private String correctAnswer;

    public Question() {
        options = new ArrayList<>();
    }

    public Question(String questionText, QuestionType type, List<String> options, String correctAnswer) {
        this.questionText = questionText;
        this.type = type;
        this.options = options != null ? new ArrayList<>(options) : new ArrayList<>();
        this.correctAnswer = correctAnswer;
    }

    public String getQuestionText() {
        return questionText;
    }

    public void setQuestionText(String questionText) {
        this.questionText = questionText;
    }

    public QuestionType getType() {
        return type;
    }

    public void setType(QuestionType type) {
        this.type = type;
    }

    public List<String> getOptions() {
        return new ArrayList<>(options);
    }

    public void setOptions(List<String> options) {
        this.options = options != null ? new ArrayList<>(options) : new ArrayList<>();
    }

    public String getCorrectAnswer() {
        return correctAnswer;
    }

    public void setCorrectAnswer(String correctAnswer) {
        this.correctAnswer = correctAnswer;
    }

    public boolean isCorrectAnswer(String studentAnswer) {
        if (correctAnswer == null || studentAnswer == null) {
            return false;
        }
        return correctAnswer.trim().equalsIgnoreCase(studentAnswer.trim());
    }

    @Override
    public String toString() {
        StringBuilder stringBuilder = new StringBuilder();
        stringBuilder.append("Question: ").append(questionText).append("\n");
        stringBuilder.append("Type: ").append(type).append("\n");

        if (type == QuestionType.MULTIPLE_CHOICE && !options.isEmpty()) {
            stringBuilder.append("Options:\n");
            for (int i = 0; i < options.size(); i++) {
                stringBuilder
                        .append("  ")
                        .append((char) ('a' + i))
                        .append(") ")
                        .append(options.get(i))
                        .append("\n");
            }
        } else if (type == QuestionType.FREE_ANSWER) {
            stringBuilder.append("(Free answer expected)\n");
        }

        return stringBuilder.toString();
    }
}
