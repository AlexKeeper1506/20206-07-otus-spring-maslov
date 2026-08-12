package ru.diasoft.library.repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import org.springframework.stereotype.Repository;
import ru.diasoft.library.domain.Comment;

import java.util.List;
import java.util.Optional;

@Repository
public class CommentRepository {

    @PersistenceContext
    private EntityManager entityManager;

    public Comment save(Comment comment) {
        if (comment.getId() == null) {
            entityManager.persist(comment);
            return comment;
        }

        return entityManager.merge(comment);
    }

    public Optional<Comment> findById(Long id) {
        TypedQuery<Comment> query = entityManager.createQuery(
                "SELECT c FROM Comment c JOIN FETCH c.book WHERE c.id = :id",
                Comment.class
        );

        query.setParameter("id", id);
        List<Comment> results = query.getResultList();
        return results.isEmpty() ? Optional.empty() : Optional.of(results.get(0));
    }

    public List<Comment> findAll() {
        TypedQuery<Comment> query = entityManager.createQuery(
                "SELECT c FROM Comment c JOIN FETCH c.book ORDER BY c.createdAt DESC",
                Comment.class
        );

        return query.getResultList();
    }

    public List<Comment> findByBookIdOrderByCreatedAtDesc(Long bookId) {
        TypedQuery<Comment> query = entityManager.createQuery(
                "SELECT c FROM Comment c JOIN FETCH c.book WHERE c.book.id = :bookId ORDER BY c.createdAt DESC",
                Comment.class
        );

        query.setParameter("bookId", bookId);
        return query.getResultList();
    }

    public void deleteByBookId(Long bookId) {
        entityManager.createQuery("DELETE FROM Comment c WHERE c.book.id = :bookId")
                .setParameter("bookId", bookId)
                .executeUpdate();
    }

    public List<Comment> findByBookIdIn(List<Long> bookIds) {
        if (bookIds.isEmpty()) {
            return List.of();
        }

        TypedQuery<Comment> query = entityManager.createQuery(
                "SELECT c FROM Comment c JOIN FETCH c.book WHERE c.book.id IN :bookIds ORDER BY c.createdAt DESC",
                Comment.class
        );

        query.setParameter("bookIds", bookIds);
        return query.getResultList();
    }

    public long count() {
        TypedQuery<Long> query = entityManager.createQuery(
                "SELECT COUNT(c) FROM Comment c",
                Long.class
        );

        return query.getSingleResult();
    }

    public boolean existsById(Long id) {
        TypedQuery<Long> query = entityManager.createQuery(
                "SELECT COUNT(c) FROM Comment c WHERE c.id = :id",
                Long.class
        );

        query.setParameter("id", id);
        return query.getSingleResult() > 0;
    }

    public void delete(Comment comment) {
        entityManager.remove(entityManager.contains(comment) ? comment : entityManager.merge(comment));
    }

    public void deleteById(Long id) {
        findById(id).ifPresent(this::delete);
    }

    public void deleteAll() {
        entityManager.createQuery("DELETE FROM Comment").executeUpdate();
    }
}