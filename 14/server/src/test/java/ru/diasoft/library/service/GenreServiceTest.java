package ru.diasoft.library.service;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.jdbc.Sql;
import ru.diasoft.library.dto.request.GenreRequest;
import ru.diasoft.library.dto.response.GenreResponse;
import ru.diasoft.library.repository.GenreRepository;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DataJpaTest
@Import(GenreServiceImpl.class)
@Sql(scripts = "classpath:test-data.sql")
public class GenreServiceTest {

    @Autowired
    private GenreRepository genreRepository;

    @Autowired
    private GenreService genreService;

    @AfterEach
    void cleanUp() {
        genreRepository.deleteAll();
    }

    @Test
    @DisplayName("Should get all genres")
    void shouldGetAllGenres() {
        List<GenreResponse> genres = genreService.getAllGenres();
        assertThat(genres).hasSize(8);
    }

    @Test
    @DisplayName("Should create genre")
    void shouldCreateGenre() {
        GenreRequest request = new GenreRequest("New Genre");
        GenreResponse genre = genreService.createGenre(request);

        assertThat(genre.getId()).isNotNull();
        assertThat(genre.getName()).isEqualTo("New Genre");
    }

    @Test
    @DisplayName("Should update genre")
    void shouldUpdateGenre() {
        GenreRequest request = new GenreRequest("Updated Programming");
        genreService.updateGenre(1L, request);

        GenreResponse genre = genreService.getGenreById(1L);
        assertThat(genre.getName()).isEqualTo("Updated Programming");
    }

    @Test
    @DisplayName("Should delete genre")
    void shouldDeleteGenre() {
        genreService.deleteGenre(1L);
        List<GenreResponse> genres = genreService.getAllGenres();
        assertThat(genres).hasSize(7);
    }

    @Test
    @DisplayName("Should throw exception when updating non-existent genre")
    void shouldThrowExceptionForNonExistentGenre() {
        GenreRequest request = new GenreRequest("Updated Programming");
        assertThatThrownBy(() -> genreService.updateGenre(999L, request))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Genre not found");
    }
}
