package ru.diasoft.library.dao;

import org.springframework.jdbc.core.ResultSetExtractor;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import ru.diasoft.library.domain.Author;
import ru.diasoft.library.domain.Book;
import ru.diasoft.library.domain.Genre;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.*;

@Repository
public class BookDao {

    private final NamedParameterJdbcTemplate jdbcTemplate;

    public BookDao(NamedParameterJdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Transactional
    public Book save(Book book) {
        if (book.getId() == null) {
            return insert(book);
        }

        return update(book);
    }

    private Book insert(Book book) {
        // Use ? placeholders, not :named parameters
        String sql = "INSERT INTO books (title, isbn, publication_year) VALUES (?, ?, ?)";

        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcTemplate.getJdbcTemplate().update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, new String[]{"id"});
            ps.setString(1, book.getTitle());
            ps.setString(2, book.getIsbn());
            ps.setObject(3, book.getPublicationYear());
            return ps;
        }, keyHolder);

        book.setId(keyHolder.getKey().longValue());

        if (book.getAuthors() != null && !book.getAuthors().isEmpty()) {
            saveBookAuthors(book.getId(), book.getAuthors());
        }

        if (book.getGenres() != null && !book.getGenres().isEmpty()) {
            saveBookGenres(book.getId(), book.getGenres());
        }

        return book;
    }

    private Book update(Book book) {
        String sql = "UPDATE books SET title = ?, isbn = ?, publication_year = ? WHERE id = ?";

        jdbcTemplate.getJdbcTemplate().update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setString(1, book.getTitle());
            ps.setString(2, book.getIsbn());
            ps.setObject(3, book.getPublicationYear());
            ps.setLong(4, book.getId());
            return ps;
        });

        deleteBookAuthors(book.getId());
        deleteBookGenres(book.getId());

        if (book.getAuthors() != null && !book.getAuthors().isEmpty()) {
            saveBookAuthors(book.getId(), book.getAuthors());
        }

        if (book.getGenres() != null && !book.getGenres().isEmpty()) {
            saveBookGenres(book.getId(), book.getGenres());
        }

        return book;
    }

    private void saveBookAuthors(Long bookId, Set<Author> authors) {
        String sql = "INSERT INTO book_authors (book_id, author_id) VALUES (?, ?)";

        for (Author author : authors) {
            jdbcTemplate.getJdbcTemplate().update(connection -> {
                PreparedStatement ps = connection.prepareStatement(sql);
                ps.setLong(1, bookId);
                ps.setLong(2, author.getId());
                return ps;
            });
        }
    }

    private void saveBookGenres(Long bookId, Set<Genre> genres) {
        String sql = "INSERT INTO book_genres (book_id, genre_id) VALUES (?, ?)";

        for (Genre genre : genres) {
            jdbcTemplate.getJdbcTemplate().update(connection -> {
                PreparedStatement ps = connection.prepareStatement(sql);
                ps.setLong(1, bookId);
                ps.setLong(2, genre.getId());
                return ps;
            });
        }
    }

    private void deleteBookAuthors(Long bookId) {
        String sql = "DELETE FROM book_authors WHERE book_id = ?";

        jdbcTemplate.getJdbcTemplate().update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setLong(1, bookId);
            return ps;
        });
    }

    private void deleteBookGenres(Long bookId) {
        String sql = "DELETE FROM book_genres WHERE book_id = ?";

        jdbcTemplate.getJdbcTemplate().update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setLong(1, bookId);
            return ps;
        });
    }

    public Optional<Book> findById(Long id) {
        String sql = "SELECT b.id as book_id, b.title, b.isbn, b.publication_year, " +
                "a.id as author_id, a.first_name, a.last_name, " +
                "g.id as genre_id, g.name as genre_name " +
                "FROM books b " +
                "LEFT JOIN book_authors ba ON b.id = ba.book_id " +
                "LEFT JOIN authors a ON ba.author_id = a.id " +
                "LEFT JOIN book_genres bg ON b.id = bg.book_id " +
                "LEFT JOIN genres g ON bg.genre_id = g.id " +
                "WHERE b.id = ?";

        List<Book> books = jdbcTemplate.getJdbcTemplate().query(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setLong(1, id);
            return ps;
        }, new BookWithDetailsExtractor());

        return books.isEmpty() ? Optional.empty() : Optional.of(books.get(0));
    }

    public List<Book> findAll() {
        String sql = "SELECT b.id as book_id, b.title, b.isbn, b.publication_year, " +
                "a.id as author_id, a.first_name, a.last_name, " +
                "g.id as genre_id, g.name as genre_name " +
                "FROM books b " +
                "LEFT JOIN book_authors ba ON b.id = ba.book_id " +
                "LEFT JOIN authors a ON ba.author_id = a.id " +
                "LEFT JOIN book_genres bg ON b.id = bg.book_id " +
                "LEFT JOIN genres g ON bg.genre_id = g.id " +
                "ORDER BY b.title";

        return jdbcTemplate.getJdbcTemplate().query(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql);
            return ps;
        }, new BookWithDetailsExtractor());
    }

    public List<Book> findByAuthorId(Long authorId) {
        String sql = "SELECT b.id as book_id, b.title, b.isbn, b.publication_year, " +
                "a.id as author_id, a.first_name, a.last_name, " +
                "g.id as genre_id, g.name as genre_name " +
                "FROM books b " +
                "JOIN book_authors ba ON b.id = ba.book_id " +
                "LEFT JOIN authors a ON ba.author_id = a.id " +
                "LEFT JOIN book_genres bg ON b.id = bg.book_id " +
                "LEFT JOIN genres g ON bg.genre_id = g.id " +
                "WHERE b.id IN (SELECT book_id FROM book_authors WHERE author_id = ?) " +
                "ORDER BY b.title";

        return jdbcTemplate.getJdbcTemplate().query(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setLong(1, authorId);
            return ps;
        }, new BookWithDetailsExtractor());
    }

    public List<Book> findByGenreId(Long genreId) {
        String sql = "SELECT b.id as book_id, b.title, b.isbn, b.publication_year, " +
                "a.id as author_id, a.first_name, a.last_name, " +
                "g.id as genre_id, g.name as genre_name " +
                "FROM books b " +
                "JOIN book_genres bg ON b.id = bg.book_id " +
                "LEFT JOIN book_authors ba ON b.id = ba.book_id " +
                "LEFT JOIN authors a ON ba.author_id = a.id " +
                "LEFT JOIN genres g ON bg.genre_id = g.id " +
                "WHERE b.id IN (SELECT book_id FROM book_genres WHERE genre_id = ?) " +
                "ORDER BY b.title";

        return jdbcTemplate.getJdbcTemplate().query(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setLong(1, genreId);
            return ps;
        }, new BookWithDetailsExtractor());
    }

    @Transactional
    public void deleteById(Long id) {
        deleteBookAuthors(id);
        deleteBookGenres(id);

        String sql = "DELETE FROM books WHERE id = ?";

        jdbcTemplate.getJdbcTemplate().update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setLong(1, id);
            return ps;
        });
    }

    private static class BookWithDetailsExtractor implements ResultSetExtractor<List<Book>> {
        @Override
        public List<Book> extractData(ResultSet rs) throws SQLException {
            Map<Long, Book> bookMap = new LinkedHashMap<>();

            while (rs.next()) {
                Long bookId = rs.getLong("book_id");
                Book book = bookMap.get(bookId);

                if (book == null) {
                    book = new Book();
                    book.setId(bookId);
                    book.setTitle(rs.getString("title"));
                    book.setIsbn(rs.getString("isbn"));
                    book.setPublicationYear(rs.getInt("publication_year"));
                    book.setAuthors(new HashSet<>());
                    book.setGenres(new HashSet<>());
                    bookMap.put(bookId, book);
                }

                long authorId = rs.getLong("author_id");
                if (!rs.wasNull()) {
                    Author author = new Author();
                    author.setId(authorId);
                    author.setFirstName(rs.getString("first_name"));
                    author.setLastName(rs.getString("last_name"));
                    book.addAuthor(author);
                }

                long genreId = rs.getLong("genre_id");
                if (!rs.wasNull()) {
                    Genre genre = new Genre();
                    genre.setId(genreId);
                    genre.setName(rs.getString("genre_name"));
                    book.addGenre(genre);
                }
            }

            return new ArrayList<>(bookMap.values());
        }
    }
}
