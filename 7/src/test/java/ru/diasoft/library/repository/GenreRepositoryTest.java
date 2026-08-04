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
import ru.diasoft.library.domain.Genre;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest(includeFilters = @ComponentScan.Filter(type = FilterType.ANNOTATION, classes = Repository.class))
@Sql(scripts = "classpath:test-data.sql")
class GenreRepositoryTest {

    @Autowired
    private GenreRepository genreRepository;

    @AfterEach
    void cleanUp() {
        genreRepository.deleteAll();
    }

    @Test
    @DisplayName("Should find genre by id")
    void shouldFindGenreById() {
        Optional<Genre> genre = genreRepository.findById(1L);

        assertThat(genre).isPresent();
        assertThat(genre.get().getName()).isEqualTo("Programming");
    }

    @Test
    @DisplayName("Should find genre by name")
    void shouldFindGenreByName() {
        Optional<Genre> genre = genreRepository.findByNameIgnoreCase("Programming");

        assertThat(genre).isPresent();
        assertThat(genre.get().getName()).isEqualTo("Programming");
    }

    @Test
    @DisplayName("Should find genre by name case insensitive")
    void shouldFindGenreByNameCaseInsensitive() {
        Optional<Genre> genre = genreRepository.findByNameIgnoreCase("programming");

        assertThat(genre).isPresent();
        assertThat(genre.get().getName()).isEqualTo("Programming");
    }

    @Test
    @DisplayName("Should find all genres")
    void shouldFindAllGenres() {
        List<Genre> genres = genreRepository.findAll();
        assertThat(genres).hasSize(8);
    }

    @Test
    @DisplayName("Should save new genre")
    void shouldSaveNewGenre() {
        Genre genre = new Genre("Science Fiction");
        Genre savedGenre = genreRepository.save(genre);

        assertThat(savedGenre.getId()).isNotNull();
        assertThat(savedGenre.getName()).isEqualTo("Science Fiction");
    }

    @Test
    @DisplayName("Should update existing genre")
    void shouldUpdateGenre() {
        Genre genre = genreRepository.findById(1L).orElseThrow();
        genre.setName("Updated Programming");

        Genre updatedGenre = genreRepository.save(genre);

        assertThat(updatedGenre.getName()).isEqualTo("Updated Programming");
    }

    @Test
    @DisplayName("Should delete genre by id")
    void shouldDeleteGenre() {
        genreRepository.deleteById(4L);
        List<Genre> genres = genreRepository.findAll();
        assertThat(genres).hasSize(7);
    }
}