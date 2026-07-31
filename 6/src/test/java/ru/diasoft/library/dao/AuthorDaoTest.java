package ru.diasoft.library.dao;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import ru.diasoft.library.BasicIntegrationTest;
import ru.diasoft.library.domain.Author;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

class AuthorDaoTest extends BasicIntegrationTest {

    @Autowired
    private AuthorDao authorDao;

    @Test
    @DisplayName("Should save new author")
    void shouldSaveNewAuthor() {
        Author author = new Author("John", "Doe");
        Author savedAuthor = authorDao.save(author);

        assertThat(savedAuthor.getId()).isNotNull();
        assertThat(savedAuthor.getFirstName()).isEqualTo("John");
        assertThat(savedAuthor.getLastName()).isEqualTo("Doe");

        List<Author> allAuthors = authorDao.findAll();
        assertThat(allAuthors).hasSize(9);
    }

    @Test
    @DisplayName("Should find author by id")
    void shouldFindAuthorById() {
        Optional<Author> author = authorDao.findById(1L);

        assertThat(author).isPresent();
        assertThat(author.get().getFirstName()).isEqualTo("Joshua");
        assertThat(author.get().getLastName()).isEqualTo("Bloch");
    }

    @Test
    @DisplayName("Should return empty optional when author not found")
    void shouldReturnEmptyWhenAuthorNotFound() {
        Optional<Author> author = authorDao.findById(999L);
        assertThat(author).isEmpty();
    }

    @Test
    @DisplayName("Should find all authors")
    void shouldFindAllAuthors() {
        List<Author> authors = authorDao.findAll();
        assertThat(authors).hasSize(8);
    }

    @Test
    @DisplayName("Should find authors by exact last name")
    void shouldFindAuthorsByExactLastName() {
        List<Author> authors = authorDao.findByLastName("Bloch");
        assertThat(authors).hasSize(1);
        assertThat(authors.get(0).getFullName()).isEqualTo("Joshua Bloch");
    }

    @Test
    @DisplayName("Should find authors by partial last name")
    void shouldFindAuthorsByPartialLastName() {
        List<Author> authors = authorDao.findByLastName("art");
        assertThat(authors).hasSize(1); // Only Robert Martin contains "art"
        assertThat(authors.get(0).getLastName()).isEqualTo("Martin");
        assertThat(authors.get(0).getFirstName()).isEqualTo("Robert");
    }

    @Test
    @DisplayName("Should find multiple authors by partial last name")
    void shouldFindMultipleAuthorsByPartialLastName() {
        authorDao.save(new Author("George", "Martinez"));

        List<Author> authors = authorDao.findByLastName("art");
        assertThat(authors).hasSize(2);
        assertThat(authors).extracting(Author::getLastName)
                .allMatch(name -> name.toLowerCase().contains("art"));
        assertThat(authors).extracting(Author::getLastName)
                .containsExactlyInAnyOrder("Martin", "Martinez");
    }

    @Test
    @DisplayName("Should find authors by case insensitive partial match")
    void shouldFindAuthorsByCaseInsensitivePartialMatch() {
        List<Author> authors = authorDao.findByLastName("BLOC");
        assertThat(authors).hasSize(1);
        assertThat(authors.get(0).getLastName()).isEqualTo("Bloch");
    }

    @Test
    @DisplayName("Should return empty list when no authors match partial last name")
    void shouldReturnEmptyListForNoMatch() {
        List<Author> authors = authorDao.findByLastName("XYZ123");
        assertThat(authors).isEmpty();
    }
}