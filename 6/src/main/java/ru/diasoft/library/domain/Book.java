package ru.diasoft.library.domain;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

public class Book {

    private Long id;
    private String title;
    private String isbn;
    private Integer publicationYear;
    private Set<Author> authors = new HashSet<>();
    private Set<Genre> genres = new HashSet<>();

    public Book() {}

    public Book(String title, String isbn, Integer publicationYear) {
        this.title = title;
        this.isbn = isbn;
        this.publicationYear = publicationYear;
    }

    public Book(Long id, String title, String isbn, Integer publicationYear) {
        this.id = id;
        this.title = title;
        this.isbn = isbn;
        this.publicationYear = publicationYear;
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

    public Set<Author> getAuthors() {
        return new HashSet<>(authors);
    }

    public void setAuthors(Set<Author> authors) {
        this.authors = authors != null ? new HashSet<>(authors) : new HashSet<>();
    }

    public void addAuthor(Author author) {
        this.authors.add(author);
    }

    public Set<Genre> getGenres() {
        return new HashSet<>(genres);
    }

    public void setGenres(Set<Genre> genres) {
        this.genres = genres != null ? new HashSet<>(genres) : new HashSet<>();
    }

    public void addGenre(Genre genre) {
        this.genres.add(genre);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }

        if (o == null || getClass() != o.getClass()) {
            return false;
        }

        Book book = (Book) o;
        return Objects.equals(id, book.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Book{" +
                "id=" + id +
                ", title='" + title + '\'' +
                ", isbn='" + isbn + '\'' +
                ", publicationYear=" + publicationYear +
                '}';
    }
}