package ru.diasoft.transformation.domain;

import java.time.LocalDateTime;

public class Chrysalis {

    private String id;
    private String name;
    private LocalDateTime formationDate;
    private String location;
    private double size;
    private String originColor;
    private boolean isProtected;

    public Chrysalis() {
        this.formationDate = LocalDateTime.now();
    }

    public Chrysalis(String id, String name, String location, double size, String originColor) {
        this.id = id;
        this.name = name;
        this.location = location;
        this.size = size;
        this.originColor = originColor;
        this.formationDate = LocalDateTime.now();
        this.isProtected = true;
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

    public LocalDateTime getFormationDate() {
        return formationDate;
    }

    public void setFormationDate(LocalDateTime formationDate) {
        this.formationDate = formationDate;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public double getSize() {
        return size;
    }

    public void setSize(double size) {
        this.size = size;
    }

    public String getOriginColor() {
        return originColor;
    }

    public void setOriginColor(String originColor) {
        this.originColor = originColor;
    }

    public boolean isProtected() {
        return isProtected;
    }

    public void setProtected(boolean aProtected) {
        isProtected = aProtected;
    }

    @Override
    public String toString() {
        return String.format("Chrysalis{id='%s', name='%s', location='%s', size=%.2f, formed=%s}",
                id, name, location, size, formationDate);
    }
}
