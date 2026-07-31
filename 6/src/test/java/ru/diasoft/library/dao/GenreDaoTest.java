package ru.diasoft.library.dao;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import ru.diasoft.library.BasicIntegrationTest;
import ru.diasoft.library.domain.Genre;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

class GenreDaoTest extends BasicIntegrationTest {

    @Autowired
    private GenreDao genreDao;

    @Test
    @DisplayName("Should find genre by id")
    void shouldFindGenreById() {
        Optional<Genre> genre = genreDao.findById(1L);

        assertThat(genre).isPresent();
        assertThat(genre.get().getName()).isEqualTo("Programming");
    }

    @Test
    @DisplayName("Should find genre by name")
    void shouldFindGenreByName() {
        Optional<Genre> genre = genreDao.findByName("Programming");

        assertThat(genre).isPresent();
        assertThat(genre.get().getName()).isEqualTo("Programming");
    }

    @Test
    @DisplayName("Should find all genres")
    void shouldFindAllGenres() {
        List<Genre> genres = genreDao.findAll();
        assertThat(genres).hasSize(8);
    }
}
