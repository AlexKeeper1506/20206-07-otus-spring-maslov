package ru.diasoft.library.dao;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import ru.diasoft.library.BasicIntegrationTest;
import ru.diasoft.library.domain.Author;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

public class AuthorDaoModifyingTest extends BasicIntegrationTest {

    @Autowired
    private AuthorDao authorDao;

    @Test
    @DisplayName("Should delete author by id")
    void shouldDeleteAuthor() {
        authorDao.deleteById(4L);

        Optional<Author> deleted = authorDao.findById(4L);
        assertThat(deleted).isEmpty();

        List<Author> authors = authorDao.findAll();
        assertThat(authors).hasSize(7);
    }

    @Test
    @DisplayName("Should update existing author")
    void shouldUpdateAuthor() {
        Author author = new Author(1L, "Updated", "Name");
        Author updatedAuthor = authorDao.save(author);

        assertThat(updatedAuthor.getFirstName()).isEqualTo("Updated");
        assertThat(updatedAuthor.getLastName()).isEqualTo("Name");

        Optional<Author> retrieved = authorDao.findById(1L);
        assertThat(retrieved).isPresent();
        assertThat(retrieved.get().getFirstName()).isEqualTo("Updated");
    }
}
