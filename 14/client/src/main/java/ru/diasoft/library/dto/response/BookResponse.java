package ru.diasoft.library.dto.response;

import ru.diasoft.library.dto.general.AuthorDto;
import ru.diasoft.library.dto.general.CommentDto;
import ru.diasoft.library.dto.general.GenreDto;

import java.util.*;

public class BookResponse {

    private Long id;
    private String title;
    private String isbn;
    private Integer publicationYear;
    private Set<AuthorDto> authors = new HashSet<>();
    private Set<GenreDto> genres = new HashSet<>();
    private List<CommentDto> comments = new ArrayList<>();

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getIsbn() {
        return isbn;
    }

    public void setIsbn(String isbn) {
        this.isbn = isbn;
    }

    public Integer getPublicationYear() {
        return publicationYear;
    }

    public void setPublicationYear(Integer publicationYear) {
        this.publicationYear = publicationYear;
    }

    public Set<AuthorDto> getAuthors() {
        return new HashSet<>(authors);
    }

    public void setAuthors(Set<AuthorDto> authors) {
        this.authors = authors != null ? new HashSet<>(authors) : new HashSet<>();
    }

    public Set<GenreDto> getGenres() {
        return new HashSet<>(genres);
    }

    public void setGenres(Set<GenreDto> genres) {
        this.genres = genres != null ? new HashSet<>(genres) : new HashSet<>();
    }

    public List<CommentDto> getComments() {
        return new ArrayList<>(comments);
    }

    public void setComments(List<CommentDto> comments) {
        this.comments = comments != null ? new ArrayList<>(comments) : new ArrayList<>();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }

        if (o == null || getClass() != o.getClass()) {
            return false;
        }

        BookResponse bookResponse = (BookResponse) o;
        return Objects.equals(id, bookResponse.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
