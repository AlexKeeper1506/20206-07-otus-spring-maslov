package ru.diasoft.library.dao;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;
import ru.diasoft.library.domain.Author;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

@Repository
public class AuthorDao {

    private final NamedParameterJdbcTemplate jdbcTemplate;
    private static final RowMapper<Author> AUTHOR_ROW_MAPPER = new AuthorRowMapper();

    public AuthorDao(NamedParameterJdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public Author save(Author author) {
        if (author.getId() == null) {
            return insert(author);
        }

        return update(author);
    }

    private Author insert(Author author) {
        String sql = "INSERT INTO authors (first_name, last_name) VALUES (?, ?)";

        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcTemplate.getJdbcTemplate().update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, new String[]{"id"});
            ps.setString(1, author.getFirstName());
            ps.setString(2, author.getLastName());
            return ps;
        }, keyHolder);

        author.setId(keyHolder.getKey().longValue());
        return author;
    }

    private Author update(Author author) {
        String sql = "UPDATE authors SET first_name = ?, last_name = ? WHERE id = ?";

        jdbcTemplate.getJdbcTemplate().update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setString(1, author.getFirstName());
            ps.setString(2, author.getLastName());
            ps.setLong(3, author.getId());
            return ps;
        });

        return author;
    }

    public Optional<Author> findById(Long id) {
        String sql = "SELECT id, first_name, last_name FROM authors WHERE id = ?";

        List<Author> authors = jdbcTemplate.getJdbcTemplate().query(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setLong(1, id);
            return ps;
        }, AUTHOR_ROW_MAPPER);

        return authors.isEmpty() ? Optional.empty() : Optional.of(authors.get(0));
    }

    public List<Author> findAll() {
        String sql = "SELECT id, first_name, last_name FROM authors ORDER BY last_name, first_name";
        return jdbcTemplate.query(sql, AUTHOR_ROW_MAPPER);
    }

    public List<Author> findByLastName(String lastName) {
        String sql = "SELECT id, first_name, last_name FROM authors WHERE LOWER(last_name) LIKE LOWER(?)";

        return jdbcTemplate.getJdbcTemplate().query(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setString(1, "%" + lastName + "%");
            return ps;
        }, AUTHOR_ROW_MAPPER);
    }

    public void deleteById(Long id) {
        String sql = "DELETE FROM authors WHERE id = ?";

        jdbcTemplate.getJdbcTemplate().update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setLong(1, id);
            return ps;
        });
    }

    private static class AuthorRowMapper implements RowMapper<Author> {
        @Override
        public Author mapRow(ResultSet rs, int rowNum) throws SQLException {
            Author author = new Author();
            author.setId(rs.getLong("id"));
            author.setFirstName(rs.getString("first_name"));
            author.setLastName(rs.getString("last_name"));
            return author;
        }
    }
}
