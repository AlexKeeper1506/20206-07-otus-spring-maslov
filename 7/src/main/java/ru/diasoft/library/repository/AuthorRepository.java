package ru.diasoft.library.repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import org.springframework.stereotype.Repository;
import ru.diasoft.library.domain.Author;

import java.util.List;
import java.util.Optional;

@Repository
public class AuthorRepository {

    @PersistenceContext
    private EntityManager entityManager;

    public Author save(Author author) {
        if (author.getId() == null) {
            entityManager.persist(author);
            return author;
        }

        return entityManager.merge(author);
    }

    public Optional<Author> findById(Long id) {
        return Optional.ofNullable(entityManager.find(Author.class, id));
    }

    public List<Author> findAll() {
        TypedQuery<Author> query = entityManager.createQuery(
                "SELECT a FROM Author a ORDER BY a.lastName ASC, a.firstName ASC",
                Author.class
        );

        return query.getResultList();
    }

    public List<Author> findByLastNameContainingIgnoreCase(String lastName) {
        TypedQuery<Author> query = entityManager.createQuery(
                "SELECT a FROM Author a WHERE LOWER(a.lastName) LIKE LOWER(:lastName)",
                Author.class
        );

        query.setParameter("lastName", "%" + lastName + "%");
        return query.getResultList();
    }

    public void delete(Author author) {
        entityManager.remove(entityManager.contains(author) ? author : entityManager.merge(author));
    }

    public void deleteById(Long id) {
        findById(id).ifPresent(this::delete);
    }

    public void deleteAll() {
        entityManager.createQuery("DELETE FROM Author").executeUpdate();
    }
}