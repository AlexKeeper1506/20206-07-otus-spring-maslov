package ru.diasoft.library.dao;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import ru.diasoft.library.BasicIntegrationTest;
import ru.diasoft.library.domain.Book;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

class BookDaoTest extends BasicIntegrationTest {

    @Autowired
    private BookDao bookDao;

    @Autowired
    private AuthorDao authorDao;

    @Autowired
    private GenreDao genreDao;

    @Test
    @DisplayName("Should find book by id")
    void shouldFindBookById() {
        Optional<Book> book = bookDao.findById(1L);

        assertThat(book).isPresent();
        assertThat(book.get().getTitle()).isEqualTo("Effective Java");
        assertThat(book.get().getAuthors()).hasSize(1);
        assertThat(book.get().getGenres()).hasSize(2);
    }

    @Test
    @DisplayName("Should find all books")
    void shouldFindAllBooks() {
        List<Book> books = bookDao.findAll();
        assertThat(books).hasSize(8);
    }

    @Test
    @DisplayName("Should find books by author")
    void shouldFindBooksByAuthor() {
        List<Book> books = bookDao.findByAuthorId(1L);
        assertThat(books).hasSize(1);
        assertThat(books.get(0).getTitle()).isEqualTo("Effective Java");
    }

    @Test
    @DisplayName("Should find books by genre")
    void shouldFindBooksByGenre() {
        List<Book> books = bookDao.findByGenreId(1L);
        assertThat(books).hasSize(6);
    }

    @Test
    @DisplayName("Should delete book")
    void shouldDeleteBook() {
        bookDao.deleteById(3L);
        List<Book> books = bookDao.findAll();
        assertThat(books).hasSize(7);
    }
}
