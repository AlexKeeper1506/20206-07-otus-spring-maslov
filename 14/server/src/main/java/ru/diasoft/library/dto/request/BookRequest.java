package ru.diasoft.library.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.Set;

public class BookRequest {

    @NotBlank(message = "Title is required")
    private String title;

    @NotBlank(message = "ISBN is required")
    @Size(max = 20, message = "isbn must not exceed 20 characters")
    private String isbn;

    private Integer publicationYear;
    private Set<Long> authorIds;
    private Set<Long> genreIds;

    public BookRequest() {}

    public BookRequest(String title, String isbn, Integer publicationYear, Set<Long> authorIds, Set<Long> genreIds) {
        this.title = title;
        this.isbn = isbn;
        this.publicationYear = publicationYear;
        this.authorIds = authorIds;
        this.genreIds = genreIds;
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

    public Set<Long> getAuthorIds() {
        return authorIds;
    }

    public void setAuthorIds(Set<Long> authorIds) {
        this.authorIds = authorIds;
    }

    public Set<Long> getGenreIds() {
        return genreIds;
    }

    public void setGenreIds(Set<Long> genreIds) {
        this.genreIds = genreIds;
    }
}
