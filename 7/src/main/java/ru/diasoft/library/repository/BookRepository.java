package ru.diasoft.library.repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import org.springframework.stereotype.Repository;
import ru.diasoft.library.domain.Book;

import java.util.List;
import java.util.Optional;

@Repository
public class BookRepository {

    @PersistenceContext
    private EntityManager entityManager;

    public Book save(Book book) {
        if (book.getId() == null) {
            entityManager.persist(book);
            return book;
        }

        return entityManager.merge(book);
    }

    public Optional<Book> findById(Long id) {
        TypedQuery<Book> query = entityManager.createQuery(
                "SELECT DISTINCT b FROM Book b " +
                        "LEFT JOIN FETCH b.authors " +
                        "LEFT JOIN FETCH b.genres " +
                        "WHERE b.id = :id",
                Book.class
        );

        query.setParameter("id", id);
        List<Book> results = query.getResultList();
        return results.isEmpty() ? Optional.empty() : Optional.of(results.get(0));
    }

    public List<Book> findAllByOrderByTitleAsc() {
        TypedQuery<Book> query = entityManager.createQuery(
                "SELECT DISTINCT b FROM Book b " +
                        "LEFT JOIN FETCH b.authors " +
                        "LEFT JOIN FETCH b.genres " +
                        "ORDER BY b.title",
                Book.class
        );

        return query.getResultList();
    }

    public List<Book> findByAuthorId(Long authorId) {
        TypedQuery<Book> query = entityManager.createQuery(
                "SELECT DISTINCT b FROM Book b " +
                        "JOIN b.authors a " +
                        "LEFT JOIN FETCH b.authors " +
                        "LEFT JOIN FETCH b.genres " +
                        "WHERE a.id = :authorId " +
                        "ORDER BY b.title",
                Book.class
        );

        query.setParameter("authorId", authorId);
        return query.getResultList();
    }

    public List<Book> findByGenreId(Long genreId) {
        TypedQuery<Book> query = entityManager.createQuery(
                "SELECT DISTINCT b FROM Book b " +
                        "JOIN b.genres g " +
                        "LEFT JOIN FETCH b.authors " +
                        "LEFT JOIN FETCH b.genres " +
                        "WHERE g.id = :genreId " +
                        "ORDER BY b.title",
                Book.class
        );

        query.setParameter("genreId", genreId);
        return query.getResultList();
    }

    public void delete(Book book) {
        entityManager.remove(entityManager.contains(book) ? book : entityManager.merge(book));
    }

    public void deleteById(Long id) {
        findById(id).ifPresent(this::delete);
    }

    public void deleteAll() {
        entityManager.createQuery("DELETE FROM Book").executeUpdate();
    }
}