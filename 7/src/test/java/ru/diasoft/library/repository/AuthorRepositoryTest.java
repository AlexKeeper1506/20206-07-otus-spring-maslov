package ru.diasoft.library.repository;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.stereotype.Repository;
import org.springframework.test.context.jdbc.Sql;
import ru.diasoft.library.domain.Author;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest(includeFilters = @ComponentScan.Filter(type = FilterType.ANNOTATION, classes = Repository.class))
@Sql(scripts = "classpath:test-data.sql")
class AuthorRepositoryTest {

    @Autowired
    private AuthorRepository authorRepository;

    @AfterEach
    void cleanUp() {
        authorRepository.deleteAll();
    }

    @Test
    @DisplayName("Should find author by id")
    void shouldFindAuthorById() {
        Optional<Author> author = authorRepository.findById(1L);

        assertThat(author).isPresent();
        assertThat(author.get().getFirstName()).isEqualTo("Joshua");
        assertThat(author.get().getLastName()).isEqualTo("Bloch");
    }

    @Test
    @DisplayName("Should return empty optional when author not found")
    void shouldReturnEmptyWhenAuthorNotFound() {
        Optional<Author> author = authorRepository.findById(999L);
        assertThat(author).isEmpty();
    }

    @Test
    @DisplayName("Should find all authors")
    void shouldFindAllAuthors() {
        List<Author> authors = authorRepository.findAll();
        assertThat(authors).hasSize(8);
    }

    @Test
    @DisplayName("Should find authors by partial last name")
    void shouldFindAuthorsByPartialLastName() {
        List<Author> authors = authorRepository.findByLastNameContainingIgnoreCase("art");
        assertThat(authors).hasSize(1);
        assertThat(authors.get(0).getLastName()).isEqualTo("Martin");
    }

    @Test
    @DisplayName("Should find authors by case insensitive partial match")
    void shouldFindAuthorsByCaseInsensitivePartialMatch() {
        List<Author> authors = authorRepository.findByLastNameContainingIgnoreCase("BLOC");
        assertThat(authors).hasSize(1);
        assertThat(authors.get(0).getLastName()).isEqualTo("Bloch");
    }

    @Test
    @DisplayName("Should return empty list when no authors match")
    void shouldReturnEmptyListForNoMatch() {
        List<Author> authors = authorRepository.findByLastNameContainingIgnoreCase("XYZ123");
        assertThat(authors).isEmpty();
    }

    @Test
    @DisplayName("Should save new author")
    void shouldSaveNewAuthor() {
        Author author = new Author("John", "Doe");
        Author savedAuthor = authorRepository.save(author);

        assertThat(savedAuthor.getId()).isNotNull();
        assertThat(savedAuthor.getFirstName()).isEqualTo("John");
        assertThat(savedAuthor.getLastName()).isEqualTo("Doe");
    }

    @Test
    @DisplayName("Should update existing author")
    void shouldUpdateAuthor() {
        Author author = authorRepository.findById(1L).orElseThrow();
        author.setFirstName("Updated");
        author.setLastName("Name");

        Author updatedAuthor = authorRepository.save(author);

        assertThat(updatedAuthor.getFirstName()).isEqualTo("Updated");
        assertThat(updatedAuthor.getLastName()).isEqualTo("Name");
    }

    @Test
    @DisplayName("Should delete author by id")
    void shouldDeleteAuthor() {
        authorRepository.deleteById(4L);

        Optional<Author> deleted = authorRepository.findById(4L);
        assertThat(deleted).isEmpty();

        List<Author> authors = authorRepository.findAll();
        assertThat(authors).hasSize(7);
    }
}