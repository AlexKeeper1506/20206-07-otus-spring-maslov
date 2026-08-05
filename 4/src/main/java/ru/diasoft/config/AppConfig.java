package ru.diasoft.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;

import java.util.Locale;

@Configuration
public class AppConfig {

    @Value("${app.questions.file-path}")
    private String questionsFilePath;

    @Value("${app.testing.locale}")
    private String localeString;

    @Bean
    public Resource questionsResource() {
        return new ClassPathResource(questionsFilePath);
    }

    @Bean
    public Locale locale() {
        return new Locale(localeString);
    }
}
