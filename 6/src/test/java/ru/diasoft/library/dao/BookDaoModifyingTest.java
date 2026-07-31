package ru.diasoft.library.dao;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import ru.diasoft.library.BasicIntegrationTest;
import ru.diasoft.library.domain.Author;
import ru.diasoft.library.domain.Book;
import ru.diasoft.library.domain.Genre;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class BookDaoModifyingTest extends BasicIntegrationTest {

    @Autowired
    private BookDao bookDao;

    @Autowired
    private AuthorDao authorDao;

    @Autowired
    private GenreDao genreDao;

    @Test
    @DisplayName("Should save new book")
    void shouldSaveNewBook() {
        Book book = new Book("Test Book", "123-4567890", 2023);
        Author author = authorDao.findById(1L).orElseThrow();
        Genre genre = genreDao.findById(1L).orElseThrow();

        book.setAuthors(Set.of(author));
        book.setGenres(Set.of(genre));

        Book savedBook = bookDao.save(book);

        assertThat(savedBook.getId()).isNotNull();
        assertThat(savedBook.getTitle()).isEqualTo("Test Book");
        assertThat(savedBook.getAuthors()).hasSize(1);
        assertThat(savedBook.getGenres()).hasSize(1);
    }

    @Test
    @DisplayName("Should update book")
    void shouldUpdateBook() {
        Book book = bookDao.findById(1L).orElseThrow();
        book.setTitle("Updated Effective Java");

        bookDao.save(book);

        Book updatedBook = bookDao.findById(1L).orElseThrow();
        assertThat(updatedBook.getTitle()).isEqualTo("Updated Effective Java");
    }
}
