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
import ru.diasoft.library.domain.Book;
import ru.diasoft.library.domain.Genre;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest(includeFilters = @ComponentScan.Filter(type = FilterType.ANNOTATION, classes = Repository.class))
@Sql(scripts = "classpath:test-data.sql")
class BookRepositoryTest {

    @Autowired
    private BookRepository bookRepository;

    @Autowired
    private AuthorRepository authorRepository;

    @Autowired
    private GenreRepository genreRepository;

    @AfterEach
    void cleanUp() {
        bookRepository.deleteAll();
        authorRepository.deleteAll();
        genreRepository.deleteAll();
    }

    @Test
    @DisplayName("Should find book by id with authors and genres")
    void shouldFindBookById() {
        Optional<Book> book = bookRepository.findById(1L);

        assertThat(book).isPresent();
        assertThat(book.get().getTitle()).isEqualTo("Effective Java");
        assertThat(book.get().getAuthors()).hasSize(1);
        assertThat(book.get().getGenres()).hasSize(2);
    }

    @Test
    @DisplayName("Should find all books")
    void shouldFindAllBooks() {
        List<Book> books = bookRepository.findAllByOrderByTitleAsc();
        assertThat(books).hasSize(8);
    }

    @Test
    @DisplayName("Should find books by author")
    void shouldFindBooksByAuthor() {
        List<Book> books = bookRepository.findByAuthorId(1L);
        assertThat(books).hasSize(1);
        assertThat(books.get(0).getTitle()).isEqualTo("Effective Java");
    }

    @Test
    @DisplayName("Should find books by genre")
    void shouldFindBooksByGenre() {
        List<Book> books = bookRepository.findByGenreId(1L);
        assertThat(books).hasSize(6);
    }

    @Test
    @DisplayName("Should save new book with authors and genres")
    void shouldSaveNewBook() {
        Book book = new Book("Test Book", "123-4567890", 2023);
        Author author = authorRepository.findById(1L).orElseThrow();
        Genre genre = genreRepository.findById(1L).orElseThrow();

        book.setAuthors(Set.of(author));
        book.setGenres(Set.of(genre));

        Book savedBook = bookRepository.save(book);

        assertThat(savedBook.getId()).isNotNull();
        assertThat(savedBook.getTitle()).isEqualTo("Test Book");
        assertThat(savedBook.getAuthors()).hasSize(1);
        assertThat(savedBook.getGenres()).hasSize(1);
    }

    @Test
    @DisplayName("Should update book")
    void shouldUpdateBook() {
        Book book = bookRepository.findById(1L).orElseThrow();
        book.setTitle("Updated Effective Java");

        bookRepository.save(book);

        Book updatedBook = bookRepository.findById(1L).orElseThrow();
        assertThat(updatedBook.getTitle()).isEqualTo("Updated Effective Java");
    }

    @Test
    @DisplayName("Should delete book")
    void shouldDeleteBook() {
        bookRepository.deleteById(3L);
        List<Book> books = bookRepository.findAllByOrderByTitleAsc();
        assertThat(books).hasSize(7);
    }
}