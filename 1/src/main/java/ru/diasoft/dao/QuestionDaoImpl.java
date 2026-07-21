package ru.diasoft.dao;

import ru.diasoft.model.Question;
import ru.diasoft.model.QuestionType;
import org.springframework.core.io.Resource;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class QuestionDaoImpl implements QuestionDao {

    private Resource questionsResource;

    public void setQuestionsResource(Resource questionsResource) {
        this.questionsResource = questionsResource;
    }

    @Override
    public List<Question> loadQuestions() {
        List<Question> questions = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(questionsResource.getInputStream()))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");

                if (parts.length < 2) {
                    continue;
                }

                String questionText = parts[0].trim();
                QuestionType type = QuestionType.valueOf(parts[1].trim().toUpperCase());

                List<String> options = new ArrayList<>();
                if (type == QuestionType.MULTIPLE_CHOICE && parts.length > 2) {
                    options = Arrays.asList(Arrays.copyOfRange(parts, 2, parts.length));
                }

                Question question = new Question(questionText, type, options);
                questions.add(question);
            }
        } catch (Exception exception) {
            System.err.println("Error reading questions: " + exception.getMessage());
        }

        return questions;
    }
}
