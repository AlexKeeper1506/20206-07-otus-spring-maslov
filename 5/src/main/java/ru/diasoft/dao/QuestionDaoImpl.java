package ru.diasoft.dao;

import ru.diasoft.model.Question;
import ru.diasoft.model.QuestionType;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Repository;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Repository
public class QuestionDaoImpl implements QuestionDao {

    private final Resource questionsResource;

    public QuestionDaoImpl(Resource questionsResource) {
        if (questionsResource == null) {
            throw new IllegalArgumentException("questionsResource cannot be null");
        }

        this.questionsResource = questionsResource;
    }

    @Override
    public List<Question> loadQuestions() {
        List<Question> questions = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(questionsResource.getInputStream()))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue;
                }

                String[] parts = line.split(",");

                if (parts.length < 3) {
                    continue;
                }

                String questionText = parts[0].trim();
                QuestionType type = QuestionType.valueOf(parts[1].trim().toUpperCase());
                String correctAnswer = parts[parts.length - 1].trim();

                List<String> options = new ArrayList<>();
                if (type == QuestionType.MULTIPLE_CHOICE && parts.length > 3) {
                    options = Arrays.asList(Arrays.copyOfRange(parts, 2, parts.length - 1));
                }

                Question question = new Question(questionText, type, options, correctAnswer);
                questions.add(question);
            }
        } catch (Exception exception) {
            System.err.println("Error reading questions: " + exception.getMessage());
        }

        return questions;
    }
}
