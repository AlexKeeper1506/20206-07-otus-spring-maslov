package ru.diasoft.library.dto.request;

import jakarta.validation.constraints.NotBlank;

public class GenreRequest {

    @NotBlank(message = "Name is required")
    private String name;

    public GenreRequest() {}

    public GenreRequest(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
