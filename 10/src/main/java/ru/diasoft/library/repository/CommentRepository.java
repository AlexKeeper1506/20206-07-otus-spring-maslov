package ru.diasoft.library.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import ru.diasoft.library.domain.Comment;

import java.util.List;
import java.util.Optional;

@Repository
public interface CommentRepository extends JpaRepository<Comment, Long> {

    @Query("SELECT c FROM Comment c JOIN FETCH c.book WHERE c.id = :id")
    Optional<Comment> findByIdWithBook(@Param("id") Long id);

    @Query("SELECT c FROM Comment c JOIN FETCH c.book WHERE c.book.id = :bookId ORDER BY c.createdAt DESC")
    List<Comment> findByBookIdOrderByCreatedAtDesc(@Param("bookId") Long bookId);

    void deleteByBookId(Long bookId);

    @Query("SELECT c FROM Comment c JOIN FETCH c.book WHERE c.book.id IN :bookIds ORDER BY c.createdAt DESC")
    List<Comment> findByBookIdIn(@Param("bookIds") List<Long> bookIds);
}