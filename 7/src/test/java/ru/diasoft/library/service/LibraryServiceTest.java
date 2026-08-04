package ru.diasoft.library.service;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.context.annotation.Import;
import org.springframework.stereotype.Repository;
import org.springframework.test.context.jdbc.Sql;
import ru.diasoft.library.domain.Author;
import ru.diasoft.library.domain.Book;
import ru.diasoft.library.domain.Comment;
import ru.diasoft.library.domain.Genre;
import ru.diasoft.library.repository.AuthorRepository;
import ru.diasoft.library.repository.BookRepository;
import ru.diasoft.library.repository.CommentRepository;
import ru.diasoft.library.repository.GenreRepository;

import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DataJpaTest(includeFilters = @ComponentScan.Filter(type = FilterType.ANNOTATION, classes = Repository.class))
@Import(LibraryService.class)
@Sql(scripts = "classpath:test-data.sql")
class LibraryServiceTest {

    @Autowired
    private BookRepository bookRepository;

    @Autowired
    private AuthorRepository authorRepository;

    @Autowired
    private GenreRepository genreRepository;

    @Autowired
    private CommentRepository commentRepository;

    @Autowired
    private LibraryService libraryService;

    @AfterEach
    void cleanUp() {
        bookRepository.deleteAll();
        authorRepository.deleteAll();
        genreRepository.deleteAll();
        commentRepository.deleteAll();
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
        assertThat(book.getTitle()).isEqualTo("New Book");
        assertThat(book.getIsbn()).isEqualTo("123-456");
        assertThat(book.getPublicationYear()).isEqualTo(2023);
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
    @DisplayName("Should update book with all fields")
    void shouldUpdateBookWithAllFields() {
        libraryService.updateBook(1L, "Updated Title", "999-999", 2025,
                Set.of(1L, 2L), Set.of(1L));

        Book book = libraryService.getBookById(1L).orElseThrow();
        assertThat(book.getTitle()).isEqualTo("Updated Title");
        assertThat(book.getIsbn()).isEqualTo("999-999");
        assertThat(book.getPublicationYear()).isEqualTo(2025);
        assertThat(book.getAuthors()).hasSize(2);
        assertThat(book.getGenres()).hasSize(1);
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

    @Test
    @DisplayName("Should add comment to book")
    void shouldAddCommentToBook() {
        Comment comment = libraryService.addComment(1L, "This is a great book!");

        assertThat(comment.getId()).isNotNull();
        assertThat(comment.getText()).isEqualTo("This is a great book!");
        assertThat(comment.getBook().getId()).isEqualTo(1L);
        assertThat(comment.getCreatedAt()).isNotNull();
    }

    @Test
    @DisplayName("Should get comments by book id")
    void shouldGetCommentsByBookId() {
        List<Comment> comments = libraryService.getCommentsByBookId(1L);

        assertThat(comments).hasSize(1);
        assertThat(comments.get(0).getText()).contains("must-read");
    }

    @Test
    @DisplayName("Should update comment")
    void shouldUpdateComment() {
        libraryService.updateComment(1L, "Updated comment text");

        Comment comment = libraryService.getCommentById(1L).orElseThrow();
        assertThat(comment.getText()).isEqualTo("Updated comment text");
    }

    @Test
    @DisplayName("Should delete comment")
    void shouldDeleteComment() {
        libraryService.deleteComment(1L);

        List<Comment> comments = libraryService.getCommentsByBookId(1L);
        assertThat(comments).isEmpty();
    }

    @Test
    @DisplayName("Should throw exception when adding comment to non-existent book")
    void shouldThrowExceptionWhenAddingCommentToNonExistentBook() {
        assertThatThrownBy(() -> libraryService.addComment(999L, "Comment"))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Book not found");
    }

    @Test
    @DisplayName("Should get books by author")
    void shouldGetBooksByAuthor() {
        List<Book> books = libraryService.getBooksByAuthor(1L);

        assertThat(books).hasSize(1);
        assertThat(books.get(0).getTitle()).isEqualTo("Effective Java");
    }

    @Test
    @DisplayName("Should get books by genre")
    void shouldGetBooksByGenre() {
        List<Book> books = libraryService.getBooksByGenre(1L);

        assertThat(books).hasSize(6);
        assertThat(books).extracting(Book::getTitle)
                .contains("Clean Code", "Effective Java", "Java Concurrency in Practice");
    }

    @Test
    @DisplayName("Should update author")
    void shouldUpdateAuthor() {
        libraryService.updateAuthor(1L, "Updated", "Name");

        Author author = libraryService.getAuthorById(1L).orElseThrow();
        assertThat(author.getFirstName()).isEqualTo("Updated");
        assertThat(author.getLastName()).isEqualTo("Name");
    }

    @Test
    @DisplayName("Should delete author")
    void shouldDeleteAuthor() {
        libraryService.deleteAuthor(1L);

        List<Author> authors = libraryService.getAllAuthors();
        assertThat(authors).hasSize(7);
    }

    @Test
    @DisplayName("Should find authors by last name")
    void shouldFindAuthorsByLastName() {
        List<Author> authors = libraryService.findAuthorsByLastName("Bloch");

        assertThat(authors).hasSize(1);
        assertThat(authors.get(0).getFullName()).isEqualTo("Joshua Bloch");
    }

    @Test
    @DisplayName("Should update genre")
    void shouldUpdateGenre() {
        libraryService.updateGenre(1L, "Updated Programming");

        Genre genre = libraryService.getGenreById(1L).orElseThrow();
        assertThat(genre.getName()).isEqualTo("Updated Programming");
    }

    @Test
    @DisplayName("Should delete genre")
    void shouldDeleteGenre() {
        libraryService.deleteGenre(1L);

        List<Genre> genres = libraryService.getAllGenres();
        assertThat(genres).hasSize(7);
    }

    @Test
    @DisplayName("Should throw exception when updating non-existent author")
    void shouldThrowExceptionForNonExistentAuthor() {
        assertThatThrownBy(() -> libraryService.updateAuthor(999L, "John", "Doe"))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Author not found");
    }

    @Test
    @DisplayName("Should throw exception when updating non-existent genre")
    void shouldThrowExceptionForNonExistentGenre() {
        assertThatThrownBy(() -> libraryService.updateGenre(999L, "New Name"))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Genre not found");
    }

    @Test
    @DisplayName("Should throw exception when updating non-existent comment")
    void shouldThrowExceptionForNonExistentComment() {
        assertThatThrownBy(() -> libraryService.updateComment(999L, "New text"))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Comment not found");
    }
}