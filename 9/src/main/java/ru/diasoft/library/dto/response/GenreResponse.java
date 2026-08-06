package ru.diasoft.library.dto.response;

import ru.diasoft.library.domain.Genre;

public class GenreResponse {

    private Long id;
    private String name;

    public static GenreResponse fromEntity(Genre genre) {
        GenreResponse response = new GenreResponse();
        response.setId(genre.getId());
        response.setName(genre.getName());
        return response;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
