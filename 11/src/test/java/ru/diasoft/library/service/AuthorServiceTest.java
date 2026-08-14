package ru.diasoft.library.service;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.jdbc.Sql;
import ru.diasoft.library.domain.Author;
import ru.diasoft.library.dto.request.AuthorRequest;
import ru.diasoft.library.dto.response.AuthorResponse;
import ru.diasoft.library.exception.EntityNotFoundException;
import ru.diasoft.library.repository.AuthorRepository;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DataJpaTest
@Import(AuthorServiceImpl.class)
@Sql(scripts = "classpath:test-data.sql")
public class AuthorServiceTest {

    @Autowired
    private AuthorRepository authorRepository;

    @Autowired
    private AuthorService authorService;

    @AfterEach
    void cleanUp() {
        authorRepository.deleteAll();
    }

    @Test
    @DisplayName("Should create author")
    void shouldCreateAuthor() {
        String firstName = "John";
        String lastName = "Doe";
        AuthorRequest request = new AuthorRequest(firstName, lastName);
        AuthorResponse response = authorService.createAuthor(request);

        assertThat(response.getId()).isNotNull();
        assertThat(response.getFirstName()).isEqualTo(firstName);
        assertThat(response.getLastName()).isEqualTo(lastName);

        Optional<Author> authorOpt = authorRepository.findById(response.getId());
        assertThat(authorOpt).isNotEmpty();

        Author author = authorOpt.get();
        assertThat(author.getFirstName()).isEqualTo(firstName);
        assertThat(author.getLastName()).isEqualTo(lastName);
    }

    @Test
    @DisplayName("Should update author")
    void shouldUpdateAuthor() {
        long authorId = 1L;
        String firstName = "Updated";
        String lastName = "Name";

        AuthorRequest request = new AuthorRequest(firstName, lastName);
        AuthorResponse response = authorService.updateAuthor(authorId, request);
        assertThat(response.getFirstName()).isEqualTo(firstName);
        assertThat(response.getLastName()).isEqualTo(lastName);

        Optional<Author> authorOpt = authorRepository.findById(authorId);
        assertThat(authorOpt).isNotEmpty();

        Author author = authorOpt.get();
        assertThat(author.getFirstName()).isEqualTo(firstName);
        assertThat(author.getLastName()).isEqualTo(lastName);
    }

    @Test
    @DisplayName("Should find authors by id")
    void shouldFindAuthorsById() {
        long id = 1L;
        AuthorResponse response = authorService.getAuthorById(id);
        assertThat(response.getFirstName()).isEqualTo("Joshua");
        assertThat(response.getLastName()).isEqualTo("Bloch");
    }

    @Test
    @DisplayName("Should find authors by last name")
    void shouldFindAuthorsByLastName() {
        String lastName = "Bloch";
        List<AuthorResponse> authors = authorService.getAuthorsByLastName(lastName);

        assertThat(authors).hasSize(1);
        assertThat(authors.get(0).getLastName()).isEqualTo(lastName);
    }

    @Test
    @DisplayName("Should get all authors")
    void shouldGetAllAuthors() {
        List<AuthorResponse> authors = authorService.getAllAuthors();
        assertThat(authors).hasSize(8);
    }

    @Test
    @DisplayName("Should delete author")
    void shouldDeleteAuthor() {
        authorService.deleteAuthor(1L);
        List<AuthorResponse> authors = authorService.getAllAuthors();
        assertThat(authors).hasSize(7);
    }

    @Test
    @DisplayName("Should throw exception when updating non-existent author")
    void shouldThrowExceptionForNonExistentAuthor() {
        AuthorRequest request = new AuthorRequest("John", "Doe");
        assertThatThrownBy(() -> authorService.updateAuthor(999L, request))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining("Author not found");
    }
}
