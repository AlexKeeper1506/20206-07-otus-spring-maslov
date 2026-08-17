package ru.diasoft.transformation.domain;

import java.time.LocalDateTime;
import java.util.UUID;

public class Caterpillar {

    private String id;
    private String name;
    private int age;
    private double weight;
    private String color;
    private LocalDateTime birthDate;
    private boolean isHealthy;

    public Caterpillar() {
        this.id = UUID.randomUUID().toString();
        this.birthDate = LocalDateTime.now();
    }

    public Caterpillar(String name, int age, double weight, String color, boolean isHealthy) {
        this();
        this.name = name;
        this.age = age;
        this.weight = weight;
        this.color = color;
        this.isHealthy = isHealthy;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        this.age = age;
    }

    public double getWeight() {
        return weight;
    }

    public void setWeight(double weight) {
        this.weight = weight;
    }

    public String getColor() {
        return color;
    }

    public void setColor(String color) {
        this.color = color;
    }

    public LocalDateTime getBirthDate() {
        return birthDate;
    }

    public void setBirthDate(LocalDateTime birthDate) {
        this.birthDate = birthDate;
    }

    public boolean isHealthy() {
        return isHealthy;
    }

    public void setHealthy(boolean healthy) {
        isHealthy = healthy;
    }

    @Override
    public String toString() {
        return String.format("Caterpillar{id='%s', name='%s', age=%d, weight=%.2f, color='%s', healthy=%s}",
                id, name, age, weight, color, isHealthy);
    }
}
