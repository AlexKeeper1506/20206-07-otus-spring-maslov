package ru.diasoft.transformation.domain;

import java.time.LocalDateTime;
import java.util.Set;

public class Butterfly {

    private String id;
    private String name;
    private String species;
    private Set<String> colors;
    private double wingspan;
    private LocalDateTime emergenceDate;
    private boolean canFly;
    private String beautyLevel;

    public Butterfly() {
        this.emergenceDate = LocalDateTime.now();
    }

    public Butterfly(String id, String name, String species, Set<String> colors, double wingspan, String beautyLevel) {
        this.id = id;
        this.name = name;
        this.species = species;
        this.colors = colors;
        this.wingspan = wingspan;
        this.beautyLevel = beautyLevel;
        this.emergenceDate = LocalDateTime.now();
        this.canFly = true;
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

    public String getSpecies() {
        return species;
    }

    public void setSpecies(String species) {
        this.species = species;
    }

    public Set<String> getColors() {
        return colors;
    }

    public void setColors(Set<String> colors) {
        this.colors = colors;
    }

    public double getWingspan() {
        return wingspan;
    }

    public void setWingspan(double wingspan) {
        this.wingspan = wingspan;
    }

    public LocalDateTime getEmergenceDate() {
        return emergenceDate;
    }

    public void setEmergenceDate(LocalDateTime emergenceDate) {
        this.emergenceDate = emergenceDate;
    }

    public boolean isCanFly() {
        return canFly;
    }

    public void setCanFly(boolean canFly) {
        this.canFly = canFly;
    }

    public String getBeautyLevel() {
        return beautyLevel;
    }

    public void setBeautyLevel(String beautyLevel) {
        this.beautyLevel = beautyLevel;
    }

    @Override
    public String toString() {
        return String.format("Butterfly{id='%s', name='%s', species='%s', colors=%s, wingspan=%.2f, beauty='%s'}",
                id, name, species, colors, wingspan, beautyLevel);
    }
}
