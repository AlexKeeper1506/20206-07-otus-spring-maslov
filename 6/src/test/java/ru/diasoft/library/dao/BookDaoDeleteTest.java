package ru.diasoft.library.dao;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import ru.diasoft.library.BasicIntegrationTest;
import ru.diasoft.library.domain.Book;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class BookDaoDeleteTest extends BasicIntegrationTest {

    @Autowired
    private BookDao bookDao;

    @Autowired
    private AuthorDao authorDao;

    @Autowired
    private GenreDao genreDao;

    @Test
    @DisplayName("Should delete book")
    void shouldDeleteBook() {
        bookDao.deleteById(3L);
        List<Book> books = bookDao.findAll();
        assertThat(books).hasSize(7);
    }
}
