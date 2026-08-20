package ru.diasoft.library.service;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.jdbc.Sql;
import ru.diasoft.library.domain.Book;
import ru.diasoft.library.dto.request.BookRequest;
import ru.diasoft.library.dto.response.BookResponse;
import ru.diasoft.library.exception.EntityNotFoundException;
import ru.diasoft.library.repository.BookRepository;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DataJpaTest
@Import(BookServiceImpl.class)
@Sql(scripts = "classpath:test-data.sql")
public class BookServiceTest {

    @Autowired
    private BookRepository bookRepository;

    @Autowired
    private BookService bookService;

    @AfterEach
    void cleanUp() {
        bookRepository.deleteAll();
    }

    @Test
    @DisplayName("Should get all books")
    void shouldGetAllBooks() {
        List<BookResponse> books = bookService.getAllBooks();
        assertThat(books).hasSize(8);
    }

    @Test
    @DisplayName("Should throw exception when updating non-existent book")
    void shouldThrowExceptionForNonExistentBook() {
        BookRequest request = new BookRequest("Title", null, null, null, null);
        assertThatThrownBy(() -> bookService.updateBook(999L, request))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining("Book not found");
    }

    @Test
    @DisplayName("Should create book with authors and genres")
    void shouldCreateBook() {
        String title = "New Book";
        String isbn = "123-456";
        int year = 2023;
        Set<Long> authors = Set.of(1L);
        Set<Long> genres = Set.of(1L, 2L);

        BookRequest request = new BookRequest(title, isbn, year, authors, genres);
        BookResponse response = bookService.createBook(request);

        assertThat(response.getId()).isNotNull();
        assertThat(response.getTitle()).isEqualTo(title);
        assertThat(response.getIsbn()).isEqualTo(isbn);
        assertThat(response.getPublicationYear()).isEqualTo(year);
        assertThat(response.getAuthors()).hasSize(1);
        assertThat(response.getGenres()).hasSize(2);

        Optional<Book> bookOpt = bookRepository.findBookById(response.getId());
        assertThat(bookOpt).isNotEmpty();

        Book book = bookOpt.get();
        assertThat(book.getTitle()).isEqualTo(title);
        assertThat(book.getIsbn()).isEqualTo(isbn);
        assertThat(book.getPublicationYear()).isEqualTo(year);
        assertThat(book.getAuthors()).hasSize(authors.size());
        assertThat(book.getGenres()).hasSize(genres.size());
    }

    @Test
    @DisplayName("Should update book")
    void shouldUpdateBook() {
        long bookId = 1L;
        String title = "Updated Title";
        BookRequest request = new BookRequest(title, null, null, null, null);
        BookResponse response = bookService.updateBook(bookId, request);

        assertThat(response.getTitle()).isEqualTo(title);

        Optional<Book> bookOpt = bookRepository.findBookById(bookId);
        assertThat(bookOpt).isNotEmpty();

        Book book = bookOpt.get();
        assertThat(book.getTitle()).isEqualTo(title);
        assertThat(book.getIsbn()).isEqualTo("978-0134685991");
        assertThat(book.getPublicationYear()).isEqualTo(2018);
        assertThat(book.getAuthors()).hasSize(1);
        assertThat(book.getGenres()).hasSize(2);
    }

    @Test
    @DisplayName("Should update book with all fields")
    void shouldUpdateBookWithAllFields() {
        long bookId = 1L;
        String title = "Updated Title";
        String isbn = "999-999";
        int year = 2025;
        Set<Long> authors = Set.of(1L, 2L);
        Set<Long> genres = Set.of(1L);

        BookRequest request = new BookRequest(title, isbn, year, authors, genres);
        BookResponse response = bookService.updateBook(bookId, request);

        assertThat(response.getTitle()).isEqualTo(title);
        assertThat(response.getIsbn()).isEqualTo(isbn);
        assertThat(response.getPublicationYear()).isEqualTo(year);
        assertThat(response.getAuthors()).hasSize(authors.size());
        assertThat(response.getGenres()).hasSize(genres.size());

        Optional<Book> bookOpt = bookRepository.findBookById(bookId);
        assertThat(bookOpt).isNotEmpty();

        Book book = bookOpt.get();
        assertThat(book.getTitle()).isEqualTo(title);
        assertThat(book.getIsbn()).isEqualTo(isbn);
        assertThat(book.getPublicationYear()).isEqualTo(year);
        assertThat(book.getAuthors()).hasSize(authors.size());
        assertThat(book.getGenres()).hasSize(genres.size());
    }

    @Test
    @DisplayName("Should get books by author")
    void shouldGetBooksByAuthor() {
        List<BookResponse> books = bookService.getBooksByAuthor(1L);
        assertThat(books).hasSize(1);
        assertThat(books.get(0).getTitle()).isEqualTo("Effective Java");
    }

    @Test
    @DisplayName("Should get books by genre")
    void shouldGetBooksByGenre() {
        List<BookResponse> books = bookService.getBooksByGenre(1L);
        assertThat(books).hasSize(6);
        assertThat(books).extracting(BookResponse::getTitle)
                .contains("Clean Code", "Effective Java", "Java Concurrency in Practice");
    }

    @Test
    @DisplayName("Should delete book")
    void shouldDeleteBook() {
        bookService.deleteBook(1L);
        List<BookResponse> books = bookService.getAllBooks();
        assertThat(books).hasSize(7);
    }
}
