package ru.diasoft.library.dao;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.JdbcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.jdbc.Sql;
import ru.diasoft.library.domain.Author;
import ru.diasoft.library.domain.Book;
import ru.diasoft.library.domain.Genre;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

@JdbcTest
@Import({AuthorDao.class, BookDao.class, GenreDao.class})
@Sql(scripts = "classpath:test-data.sql")
class BookDaoTest {

    @Autowired
    private BookDao bookDao;

    @Autowired
    private AuthorDao authorDao;

    @Autowired
    private GenreDao genreDao;

    @AfterEach
    void cleanUp() {
        bookDao.deleteAll();
    }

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

    @Test
    @DisplayName("Should delete book")
    void shouldDeleteBook() {
        bookDao.deleteById(3L);
        List<Book> books = bookDao.findAll();
        assertThat(books).hasSize(7);
    }
}
