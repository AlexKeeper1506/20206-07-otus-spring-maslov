package ru.diasoft.library.service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import ru.diasoft.library.BasicIntegrationTest;
import ru.diasoft.library.domain.Book;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class LibraryServiceDeleteTest extends BasicIntegrationTest {

    @Autowired
    private LibraryService libraryService;

    @Test
    @DisplayName("Should delete book")
    void shouldDeleteBook() {
        libraryService.deleteBook(1L);
        List<Book> books = libraryService.getAllBooks();
        assertThat(books).hasSize(7);
    }
}
