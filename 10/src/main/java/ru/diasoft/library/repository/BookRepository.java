package ru.diasoft.library.repository;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import ru.diasoft.library.domain.Book;

import java.util.List;
import java.util.Optional;

@Repository
public interface BookRepository extends JpaRepository<Book, Long> {

    @EntityGraph(attributePaths = {"authors", "genres"})
    Optional<Book> findBookById(Long id);

    @Query("SELECT DISTINCT b FROM Book b " +
            "LEFT JOIN FETCH b.authors " +
            "LEFT JOIN FETCH b.genres " +
            "ORDER BY b.title")
    List<Book> findAllByOrderByTitleAsc();

    @Query("SELECT DISTINCT b FROM Book b " +
            "JOIN b.authors a " +
            "WHERE a.id = :authorId " +
            "ORDER BY b.title")
    @EntityGraph(attributePaths = {"authors", "genres"})
    List<Book> findByAuthorId(@Param("authorId") Long authorId);

    @Query("SELECT DISTINCT b FROM Book b " +
            "JOIN b.genres g " +
            "WHERE g.id = :genreId " +
            "ORDER BY b.title")
    @EntityGraph(attributePaths = {"authors", "genres"})
    List<Book> findByGenreId(@Param("genreId") Long genreId);
}