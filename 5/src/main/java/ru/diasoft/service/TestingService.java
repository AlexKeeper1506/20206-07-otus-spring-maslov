package ru.diasoft.service;

import ru.diasoft.model.Student;

public interface TestingService {
    void startTesting();
    String startTestingWithStudent(Student student);
    void setPassingScore(int score);
    int getPassingScore();
}
