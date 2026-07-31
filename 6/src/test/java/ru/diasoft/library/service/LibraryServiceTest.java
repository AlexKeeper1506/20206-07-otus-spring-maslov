package ru.diasoft.library.service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import ru.diasoft.library.BasicIntegrationTest;
import ru.diasoft.library.domain.Author;
import ru.diasoft.library.domain.Book;
import ru.diasoft.library.domain.Genre;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class LibraryServiceTest extends BasicIntegrationTest {

    @Autowired
    private LibraryService libraryService;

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
}
