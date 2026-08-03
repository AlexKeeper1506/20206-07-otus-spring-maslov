package ru.diasoft.library.service;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.JdbcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.jdbc.Sql;
import ru.diasoft.library.dao.AuthorDao;
import ru.diasoft.library.dao.BookDao;
import ru.diasoft.library.dao.GenreDao;
import ru.diasoft.library.domain.Author;
import ru.diasoft.library.domain.Book;
import ru.diasoft.library.domain.Genre;

import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@JdbcTest
@Import({AuthorDao.class, BookDao.class, GenreDao.class, LibraryService.class})
@Sql(scripts = "classpath:test-data.sql")
class LibraryServiceTest {

    @Autowired
    private BookDao bookDao;

    @Autowired
    private AuthorDao authorDao;

    @Autowired
    private GenreDao genreDao;

    @Autowired
    private LibraryService libraryService;

    @AfterEach
    void cleanUp() {
        bookDao.deleteAll();
        authorDao.deleteAll();
        genreDao.deleteAll();
    }

    @Test
    @DisplayName("Should get all books")
    void shouldGetAllBooks() {
        List<Book> books = libraryService.getAllBooks();
        assertThat(books).hasSize(8);
    }

    @Test
    @DisplayName("Should throw exception when updating non-existent book")
    void shouldThrowExceptionForNonExistentBook() {
        assertThatThrownBy(() -> libraryService.updateBook(999L, "Title", null, null, null, null))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Book not found");
    }

    @Test
    @DisplayName("Should get all authors")
    void shouldGetAllAuthors() {
        List<Author> authors = libraryService.getAllAuthors();
        assertThat(authors).hasSize(8);
    }

    @Test
    @DisplayName("Should get all genres")
    void shouldGetAllGenres() {
        List<Genre> genres = libraryService.getAllGenres();
        assertThat(genres).hasSize(8);
    }

    @Test
    @DisplayName("Should create book with authors and genres")
    void shouldCreateBook() {
        Book book = libraryService.createBook(
                "New Book", "123-456", 2023,
                Set.of(1L), Set.of(1L, 2L)
        );

        assertThat(book.getId()).isNotNull();
        assertThat(book.getAuthors()).hasSize(1);
        assertThat(book.getGenres()).hasSize(2);
    }

    @Test
    @DisplayName("Should update book")
    void shouldUpdateBook() {
        libraryService.updateBook(1L, "Updated Title", null, null, null, null);

        Book book = libraryService.getBookById(1L).orElseThrow();
        assertThat(book.getTitle()).isEqualTo("Updated Title");
    }

    @Test
    @DisplayName("Should create author")
    void shouldCreateAuthor() {
        Author author = libraryService.createAuthor("John", "Doe");

        assertThat(author.getId()).isNotNull();
        assertThat(author.getFullName()).isEqualTo("John Doe");
    }

    @Test
    @DisplayName("Should create genre")
    void shouldCreateGenre() {
        Genre genre = libraryService.createGenre("New Genre");

        assertThat(genre.getId()).isNotNull();
        assertThat(genre.getName()).isEqualTo("New Genre");
    }

    @Test
    @DisplayName("Should delete book")
    void shouldDeleteBook() {
        libraryService.deleteBook(1L);
        List<Book> books = libraryService.getAllBooks();
        assertThat(books).hasSize(7);
    }
}
