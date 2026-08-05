package ru.diasoft.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;

@Configuration
public class AppConfig {

    @Value("${app.questions.file-path}")
    private String questionsFilePath;

    @Bean
    public Resource questionsResource() {
        return new ClassPathResource(questionsFilePath);
    }
}