package ru.diasoft.library.dto.response;

import ru.diasoft.library.dto.general.BookDto;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

public class AuthorResponse {

    private Long id;
    private String firstName;
    private String lastName;
    private Set<BookDto> books = new HashSet<>();

    public Long getId() {
        return id;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public Set<BookDto> getBooks() {
        return new HashSet<>(books);
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public void setBooks(Set<BookDto> books) {
        this.books = books != null ? new HashSet<>(books) : new HashSet<>();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }

        if (o == null || getClass() != o.getClass()) {
            return false;
        }

        AuthorResponse authorResponse = (AuthorResponse) o;
        return Objects.equals(id, authorResponse.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
