package ru.diasoft.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.*;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import ru.diasoft.dao.QuestionDao;
import ru.diasoft.dao.QuestionDaoImpl;
import ru.diasoft.io.InputService;

@Configuration
@PropertySource("classpath:test-application.properties")
@ComponentScan(basePackages = "ru.diasoft")
public class TestAppConfig {

    @Value("${test.questions.file.path}")
    private String testQuestionsFilePath;

    @Bean
    @Primary
    public Resource questionsResource() {
        return new ClassPathResource(testQuestionsFilePath);
    }

    @Bean
    public QuestionDao questionDao() {
        return new QuestionDaoImpl(questionsResource());
    }

    @Bean
    public InputService inputService() {
        return new InputService() {
            private String[] inputs = {"John", "Doe", "a", "b", "Java", "c", "Jupiter"};
            private int index = 0;

            @Override
            public String readLine() {
                return index < inputs.length ? inputs[index++] : "";
            }

            @Override
            public int readInt() {
                return 0;
            }
        };
    }
}
