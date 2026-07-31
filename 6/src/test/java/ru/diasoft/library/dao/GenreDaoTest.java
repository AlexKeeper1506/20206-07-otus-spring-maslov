package ru.diasoft.library.dao;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.JdbcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.jdbc.Sql;
import ru.diasoft.library.domain.Genre;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@JdbcTest
@Import(GenreDao.class)
@Sql(scripts = "classpath:test-data.sql")
class GenreDaoTest {

    @Autowired
    private GenreDao genreDao;

    @AfterEach
    void cleanUp() {
        genreDao.deleteAll();
    }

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

    @Test
    @DisplayName("Should save new genre")
    void shouldSaveNewGenre() {
        Genre genre = new Genre("Science Fiction");
        Genre savedGenre = genreDao.save(genre);

        assertThat(savedGenre.getId()).isNotNull();
        assertThat(savedGenre.getName()).isEqualTo("Science Fiction");
    }

    @Test
    @DisplayName("Should update existing genre")
    void shouldUpdateGenre() {
        Genre genre = new Genre(1L, "Updated Programming");
        Genre updatedGenre = genreDao.save(genre);

        assertThat(updatedGenre.getName()).isEqualTo("Updated Programming");
    }

    @Test
    @DisplayName("Should delete genre by id")
    void shouldDeleteGenre() {
        genreDao.deleteById(4L);
        List<Genre> genres = genreDao.findAll();
        assertThat(genres).hasSize(7);
    }
}
