package ru.diasoft.library.service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import ru.diasoft.library.BasicIntegrationTest;
import ru.diasoft.library.domain.Author;
import ru.diasoft.library.domain.Book;
import ru.diasoft.library.domain.Genre;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class LibraryServiceModifyingTest extends BasicIntegrationTest {

    @Autowired
    private LibraryService libraryService;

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
}
