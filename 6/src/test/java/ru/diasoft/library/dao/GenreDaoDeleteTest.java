package ru.diasoft.library.dao;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import ru.diasoft.library.BasicIntegrationTest;
import ru.diasoft.library.domain.Genre;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class GenreDaoDeleteTest extends BasicIntegrationTest {

    @Autowired
    private GenreDao genreDao;

    @Test
    @DisplayName("Should delete genre by id")
    void shouldDeleteGenre() {
        genreDao.deleteById(4L);
        List<Genre> genres = genreDao.findAll();
        assertThat(genres).hasSize(7);
    }
}
