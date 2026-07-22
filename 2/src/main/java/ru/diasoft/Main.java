package ru.diasoft;

import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import ru.diasoft.config.AppConfig;
import ru.diasoft.service.QuestionService;
import org.springframework.context.ApplicationContext;
import org.springframework.context.support.ClassPathXmlApplicationContext;
import ru.diasoft.service.TestingService;

public class Main {
    public static void main(String[] args) {
        AnnotationConfigApplicationContext context = new AnnotationConfigApplicationContext(AppConfig.class);
        TestingService testingService = context.getBean(TestingService.class);
        testingService.startTesting();
        context.close();
    }
}