package ru.diasoft.library.dao;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;
import ru.diasoft.library.domain.Genre;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

@Repository
public class GenreDao {

    private final NamedParameterJdbcTemplate jdbcTemplate;
    private static final RowMapper<Genre> GENRE_ROW_MAPPER = new GenreRowMapper();

    public GenreDao(NamedParameterJdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public Genre save(Genre genre) {
        if (genre.getId() == null) {
            return insert(genre);
        }

        return update(genre);
    }

    private Genre insert(Genre genre) {
        String sql = "INSERT INTO genres (name) VALUES (?)";

        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcTemplate.getJdbcTemplate().update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, new String[]{"id"});
            ps.setString(1, genre.getName());
            return ps;
        }, keyHolder);

        genre.setId(keyHolder.getKey().longValue());
        return genre;
    }

    private Genre update(Genre genre) {
        String sql = "UPDATE genres SET name = ? WHERE id = ?";

        jdbcTemplate.getJdbcTemplate().update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setString(1, genre.getName());
            ps.setLong(2, genre.getId());
            return ps;
        });

        return genre;
    }

    public Optional<Genre> findById(Long id) {
        String sql = "SELECT id, name FROM genres WHERE id = ?";

        List<Genre> genres = jdbcTemplate.getJdbcTemplate().query(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setLong(1, id);
            return ps;
        }, GENRE_ROW_MAPPER);

        return genres.isEmpty() ? Optional.empty() : Optional.of(genres.get(0));
    }

    public Optional<Genre> findByName(String name) {
        String sql = "SELECT id, name FROM genres WHERE LOWER(name) = LOWER(?)";

        List<Genre> genres = jdbcTemplate.getJdbcTemplate().query(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setString(1, name);
            return ps;
        }, GENRE_ROW_MAPPER);

        return genres.isEmpty() ? Optional.empty() : Optional.of(genres.get(0));
    }

    public List<Genre> findAll() {
        String sql = "SELECT id, name FROM genres ORDER BY name";
        return jdbcTemplate.query(sql, GENRE_ROW_MAPPER);
    }

    public void deleteById(Long id) {
        String sql = "DELETE FROM genres WHERE id = ?";

        jdbcTemplate.getJdbcTemplate().update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setLong(1, id);
            return ps;
        });
    }

    private static class GenreRowMapper implements RowMapper<Genre> {
        @Override
        public Genre mapRow(ResultSet rs, int rowNum) throws SQLException {
            Genre genre = new Genre();
            genre.setId(rs.getLong("id"));
            genre.setName(rs.getString("name"));
            return genre;
        }
    }
}