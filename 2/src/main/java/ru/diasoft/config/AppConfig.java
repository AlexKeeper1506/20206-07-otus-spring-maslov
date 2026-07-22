package ru.diasoft.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import ru.diasoft.dao.QuestionDao;
import ru.diasoft.dao.QuestionDaoImpl;
import ru.diasoft.io.ConsoleInputService;
import ru.diasoft.io.InputService;

@Configuration
@PropertySource("classpath:application.properties")
@ComponentScan(basePackages = "ru.diasoft")
public class AppConfig {

    @Value("${questions.file.path}")
    private String questionsFilePath;

    @Bean
    public Resource questionsResource() {
        return new ClassPathResource(questionsFilePath);
    }

    @Bean
    public QuestionDao questionDao() {
        return new QuestionDaoImpl(questionsResource());
    }

    @Bean
    public InputService inputService() {
        return new ConsoleInputService();
    }
}
