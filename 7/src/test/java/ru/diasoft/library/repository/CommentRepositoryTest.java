package ru.diasoft.library.repository;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.stereotype.Repository;
import org.springframework.test.context.jdbc.Sql;
import ru.diasoft.library.domain.Book;
import ru.diasoft.library.domain.Comment;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest(includeFilters = @ComponentScan.Filter(type = FilterType.ANNOTATION, classes = Repository.class))
@Sql(scripts = "classpath:test-data.sql")
class CommentRepositoryTest {

    @Autowired
    private CommentRepository commentRepository;

    @Autowired
    private BookRepository bookRepository;

    @AfterEach
    void cleanUp() {
        commentRepository.deleteAll();
        bookRepository.deleteAll();
    }

    // Tests for findByIdWithBook
    @Test
    @DisplayName("Should find comment by id with book eagerly loaded")
    void shouldFindCommentByIdWithBook() {
        Optional<Comment> commentOpt = commentRepository.findById(1L);

        assertThat(commentOpt).isPresent();
        Comment comment = commentOpt.get();
        assertThat(comment.getText()).contains("must-read");
        assertThat(comment.getBook()).isNotNull();
        assertThat(comment.getBook().getTitle()).isEqualTo("Effective Java");
        assertThat(comment.getBook().getId()).isEqualTo(1L);
    }

    @Test
    @DisplayName("Should return empty optional when comment not found by id")
    void shouldReturnEmptyOptionalWhenCommentNotFound() {
        Optional<Comment> commentOpt = commentRepository.findById(999L);
        assertThat(commentOpt).isEmpty();
    }

    @Test
    @DisplayName("Should find comment with book for multiple books")
    void shouldFindCommentWithBookForMultipleBooks() {
        // Book 2 has 2 comments
        Optional<Comment> commentOpt = commentRepository.findById(2L);

        assertThat(commentOpt).isPresent();
        Comment comment = commentOpt.get();
        assertThat(comment.getBook().getTitle()).isEqualTo("Clean Code");
        assertThat(comment.getBook().getAuthors()).isNotEmpty();
    }

    // Tests for findByBookIdOrderByCreatedAtDesc
    @Test
    @DisplayName("Should find comments by book id ordered by creation date descending")
    void shouldFindCommentsByBookIdOrderedByDate() {
        List<Comment> comments = commentRepository.findByBookIdOrderByCreatedAtDesc(1L);

        assertThat(comments).hasSize(1);
        assertThat(comments.get(0).getText()).contains("must-read");
        assertThat(comments.get(0).getBook()).isNotNull();
        assertThat(comments.get(0).getBook().getTitle()).isEqualTo("Effective Java");
    }

    @Test
    @DisplayName("Should find multiple comments for book with many comments")
    void shouldFindMultipleCommentsForBook() {
        // Book 5 has 5 comments
        List<Comment> comments = commentRepository.findByBookIdOrderByCreatedAtDesc(5L);

        assertThat(comments).hasSize(5);
        // Verify ordering - dates should be descending
        for (int i = 0; i < comments.size() - 1; i++) {
            assertThat(comments.get(i).getCreatedAt())
                    .isAfterOrEqualTo(comments.get(i + 1).getCreatedAt());
        }
    }

    @Test
    @DisplayName("Should return empty list when book has no comments")
    void shouldReturnEmptyListForBookWithoutComments() {
        // Book 6 has no comments
        List<Comment> comments = commentRepository.findByBookIdOrderByCreatedAtDesc(6L);
        assertThat(comments).isEmpty();
    }

    @Test
    @DisplayName("Should return empty list for non-existent book")
    void shouldReturnEmptyListForNonExistentBook() {
        List<Comment> comments = commentRepository.findByBookIdOrderByCreatedAtDesc(999L);
        assertThat(comments).isEmpty();
    }

    @Test
    @DisplayName("Should eagerly load book with each comment")
    void shouldEagerlyLoadBookWithEachComment() {
        List<Comment> comments = commentRepository.findByBookIdOrderByCreatedAtDesc(2L);

        assertThat(comments).hasSize(2);
        comments.forEach(comment -> {
            assertThat(comment.getBook()).isNotNull();
            assertThat(comment.getBook().getTitle()).isEqualTo("Clean Code");
        });
    }

    // Tests for deleteByBookId
    @Test
    @DisplayName("Should delete all comments for a specific book")
    void shouldDeleteAllCommentsForBook() {
        // Book 2 has 2 comments
        List<Comment> commentsBefore = commentRepository.findByBookIdOrderByCreatedAtDesc(2L);
        assertThat(commentsBefore).hasSize(2);

        commentRepository.deleteByBookId(2L);

        List<Comment> commentsAfter = commentRepository.findByBookIdOrderByCreatedAtDesc(2L);
        assertThat(commentsAfter).isEmpty();
    }

    @Test
    @DisplayName("Should not delete comments of other books when deleting by book id")
    void shouldNotDeleteCommentsOfOtherBooks() {
        // Book 1 has 1 comment, Book 2 has 2 comments
        commentRepository.deleteByBookId(1L);

        List<Comment> book1Comments = commentRepository.findByBookIdOrderByCreatedAtDesc(1L);
        List<Comment> book2Comments = commentRepository.findByBookIdOrderByCreatedAtDesc(2L);

        assertThat(book1Comments).isEmpty();
        assertThat(book2Comments).hasSize(2);
    }

    @Test
    @DisplayName("Should handle delete by book id when book has no comments")
    void shouldHandleDeleteByBookIdWhenNoComments() {
        // Book 6 has no comments - should not throw exception
        commentRepository.deleteByBookId(6L);

        List<Comment> comments = commentRepository.findByBookIdOrderByCreatedAtDesc(6L);
        assertThat(comments).isEmpty();
    }

    @Test
    @DisplayName("Should handle delete by non-existent book id")
    void shouldHandleDeleteByNonExistentBookId() {
        // Should not throw exception for non-existent book
        commentRepository.deleteByBookId(999L);

        // Verify existing comments are not affected
        List<Comment> allComments = commentRepository.findAll();
        assertThat(allComments).hasSize(15); // Total 15 comments in test data
    }

    // Tests for findByBookIdIn
    @Test
    @DisplayName("Should find comments for multiple book ids")
    void shouldFindCommentsForMultipleBookIds() {
        List<Long> bookIds = Arrays.asList(1L, 2L, 3L);
        List<Comment> comments = commentRepository.findByBookIdIn(bookIds);

        // Book 1: 1 comment, Book 2: 2 comments, Book 3: 3 comments = 6 total
        assertThat(comments).hasSize(6);
        comments.forEach(comment -> {
            assertThat(comment.getBook()).isNotNull();
            assertThat(bookIds).contains(comment.getBook().getId());
        });
    }

    @Test
    @DisplayName("Should find comments for books ordered by creation date descending")
    void shouldFindCommentsForBooksOrderedByDate() {
        List<Long> bookIds = Arrays.asList(1L, 2L);
        List<Comment> comments = commentRepository.findByBookIdIn(bookIds);

        assertThat(comments).hasSize(3); // 1 + 2 = 3 comments

        // Verify ordering - dates should be descending
        for (int i = 0; i < comments.size() - 1; i++) {
            assertThat(comments.get(i).getCreatedAt())
                    .isAfterOrEqualTo(comments.get(i + 1).getCreatedAt());
        }
    }

    @Test
    @DisplayName("Should return empty list when book ids list is empty")
    void shouldReturnEmptyListWhenBookIdsEmpty() {
        List<Comment> comments = commentRepository.findByBookIdIn(Collections.emptyList());
        assertThat(comments).isEmpty();
    }

    @Test
    @DisplayName("Should return empty list when no books have comments")
    void shouldReturnEmptyListWhenNoBooksHaveComments() {
        // Books 6, 7, 8 have no comments
        List<Long> bookIds = Arrays.asList(6L, 7L, 8L);
        List<Comment> comments = commentRepository.findByBookIdIn(bookIds);

        assertThat(comments).isEmpty();
    }

    @Test
    @DisplayName("Should eagerly load book for all comments in list")
    void shouldEagerlyLoadBookForAllComments() {
        List<Long> bookIds = Arrays.asList(1L, 2L, 3L, 4L, 5L);
        List<Comment> comments = commentRepository.findByBookIdIn(bookIds);

        assertThat(comments).hasSize(15); // 1+2+3+4+5 = 15 comments

        comments.forEach(comment -> {
            assertThat(comment.getBook()).isNotNull();
            assertThat(comment.getBook().getTitle()).isNotNull();
            // Verify book IDs match
            assertThat(bookIds).contains(comment.getBook().getId());
        });
    }

    @Test
    @DisplayName("Should only return comments for specified books")
    void shouldOnlyReturnCommentsForSpecifiedBooks() {
        List<Long> bookIds = Arrays.asList(1L, 5L);
        List<Comment> comments = commentRepository.findByBookIdIn(bookIds);

        assertThat(comments).hasSize(6); // 1 + 5 = 6 comments
        comments.forEach(comment -> {
            assertThat(comment.getBook().getId()).isIn(1L, 5L);
        });
    }

    // Tests for inherited JpaRepository methods
    @Test
    @DisplayName("Should find all comments")
    void shouldFindAllComments() {
        List<Comment> comments = commentRepository.findAll();
        assertThat(comments).hasSize(15); // Total 15 comments in test data
    }

    @Test
    @DisplayName("Should save new comment")
    void shouldSaveNewComment() {
        Book book = bookRepository.findById(1L).orElseThrow();
        Comment comment = new Comment("Great book!", book);

        Comment savedComment = commentRepository.save(comment);

        assertThat(savedComment.getId()).isNotNull();
        assertThat(savedComment.getText()).isEqualTo("Great book!");
        assertThat(savedComment.getBook().getId()).isEqualTo(1L);
        assertThat(savedComment.getCreatedAt()).isNotNull();
    }

    @Test
    @DisplayName("Should update existing comment")
    void shouldUpdateComment() {
        Comment comment = commentRepository.findById(1L).orElseThrow();
        String originalText = comment.getText();
        comment.setText("Updated comment text");

        Comment updatedComment = commentRepository.save(comment);

        assertThat(updatedComment.getId()).isEqualTo(1L);
        assertThat(updatedComment.getText()).isEqualTo("Updated comment text");
        assertThat(updatedComment.getText()).isNotEqualTo(originalText);
    }

    @Test
    @DisplayName("Should delete comment by id")
    void shouldDeleteCommentById() {
        commentRepository.deleteById(1L);

        Optional<Comment> deleted = commentRepository.findById(1L);
        assertThat(deleted).isEmpty();

        // Verify count decreased
        List<Comment> allComments = commentRepository.findAll();
        assertThat(allComments).hasSize(14);
    }

    @Test
    @DisplayName("Should count comments correctly")
    void shouldCountComments() {
        long count = commentRepository.count();
        assertThat(count).isEqualTo(15);
    }

    @Test
    @DisplayName("Should check if comment exists by id")
    void shouldCheckIfCommentExists() {
        assertThat(commentRepository.existsById(1L)).isTrue();
        assertThat(commentRepository.existsById(999L)).isFalse();
    }
}