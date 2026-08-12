package ru.diasoft.library.dto.response;

import ru.diasoft.library.domain.Book;
import ru.diasoft.library.dto.general.AuthorDto;
import ru.diasoft.library.dto.general.CommentDto;
import ru.diasoft.library.dto.general.GenreDto;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class BookResponse {

    private Long id;
    private String title;
    private String isbn;
    private Integer publicationYear;
    private Set<AuthorDto> authors = new HashSet<>();
    private Set<GenreDto> genres = new HashSet<>();
    private List<CommentDto> comments = new ArrayList<>();

    public static BookResponse fromEntity(Book book) {
        BookResponse response = new BookResponse();
        response.setId(book.getId());
        response.setTitle(book.getTitle());
        response.setIsbn(book.getIsbn());
        response.setPublicationYear(book.getPublicationYear());

        response.setAuthors(book.getAuthors().stream()
                .map(AuthorDto::fromEntity)
                .collect(Collectors.toSet()));

        response.setGenres(book.getGenres().stream()
                .map(GenreDto::fromEntity)
                .collect(Collectors.toSet()));

        response.setComments(book.getComments().stream()
                .map(CommentDto::fromEntity)
                .collect(Collectors.toList()));

        return response;
    }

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
}
