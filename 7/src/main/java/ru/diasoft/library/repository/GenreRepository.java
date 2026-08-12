package ru.diasoft.library.repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import org.springframework.stereotype.Repository;
import ru.diasoft.library.domain.Genre;

import java.util.List;
import java.util.Optional;

@Repository
public class GenreRepository {

    @PersistenceContext
    private EntityManager entityManager;

    public Genre save(Genre genre) {
        if (genre.getId() == null) {
            entityManager.persist(genre);
            return genre;
        }

        return entityManager.merge(genre);
    }

    public Optional<Genre> findById(Long id) {
        return Optional.ofNullable(entityManager.find(Genre.class, id));
    }

    public List<Genre> findAll() {
        TypedQuery<Genre> query = entityManager.createQuery("SELECT g FROM Genre g", Genre.class);
        return query.getResultList();
    }

    public Optional<Genre> findByNameIgnoreCase(String name) {
        TypedQuery<Genre> query = entityManager.createQuery(
                "SELECT g FROM Genre g WHERE LOWER(g.name) = LOWER(:name)",
                Genre.class
        );

        query.setParameter("name", name);
        List<Genre> results = query.getResultList();
        return results.isEmpty() ? Optional.empty() : Optional.of(results.get(0));
    }

    public void delete(Genre genre) {
        entityManager.remove(entityManager.contains(genre) ? genre : entityManager.merge(genre));
    }

    public void deleteById(Long id) {
        findById(id).ifPresent(this::delete);
    }

    public void deleteAll() {
        entityManager.createQuery("DELETE FROM Genre").executeUpdate();
    }
}