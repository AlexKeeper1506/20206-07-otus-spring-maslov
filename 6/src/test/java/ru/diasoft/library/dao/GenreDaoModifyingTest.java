package ru.diasoft.library.dao;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import ru.diasoft.library.BasicIntegrationTest;
import ru.diasoft.library.domain.Genre;

import static org.assertj.core.api.Assertions.assertThat;

class GenreDaoModifyingTest extends BasicIntegrationTest {

    @Autowired
    private GenreDao genreDao;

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
}
