package ru.diasoft.library.service;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.jdbc.Sql;
import ru.diasoft.library.dto.request.CommentRequest;
import ru.diasoft.library.dto.response.CommentResponse;
import ru.diasoft.library.repository.CommentRepository;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DataJpaTest
@Import(CommentServiceImpl.class)
@Sql(scripts = "classpath:test-data.sql")
public class CommentServiceTest {

    @Autowired
    private CommentRepository commentRepository;

    @Autowired
    private CommentService commentService;

    @AfterEach
    void cleanUp() {
        commentRepository.deleteAll();
    }

    @Test
    @DisplayName("Should add comment to book")
    void shouldAddCommentToBook() {
        CommentRequest request = new CommentRequest("This is a great book!", 1L);
        CommentResponse comment = commentService.createComment(request);
        assertThat(comment.getId()).isNotNull();
        assertThat(comment.getText()).isEqualTo("This is a great book!");
        assertThat(comment.getBookId()).isEqualTo(1L);
        assertThat(comment.getCreatedAt()).isNotNull();
    }

    @Test
    @DisplayName("Should get comments by book id")
    void shouldGetCommentsByBookId() {
        List<CommentResponse> comments = commentService.getCommentsByBookId(1L);
        assertThat(comments).hasSize(1);
        assertThat(comments.get(0).getText()).contains("must-read");
    }

    @Test
    @DisplayName("Should update comment")
    void shouldUpdateComment() {
        CommentRequest request = new CommentRequest("Updated comment text", 1L);
        commentService.updateComment(1L, request);
        CommentResponse comment = commentService.getCommentById(1L);
        assertThat(comment.getText()).isEqualTo("Updated comment text");
    }

    @Test
    @DisplayName("Should delete comment")
    void shouldDeleteComment() {
        commentService.deleteComment(1L);
        List<CommentResponse> comments = commentService.getCommentsByBookId(1L);
        assertThat(comments).isEmpty();
    }

    @Test
    @DisplayName("Should throw exception when adding comment to non-existent book")
    void shouldThrowExceptionWhenAddingCommentToNonExistentBook() {
        CommentRequest request = new CommentRequest("Comment", 999L);
        assertThatThrownBy(() -> commentService.createComment(request))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Book not found");
    }

    @Test
    @DisplayName("Should throw exception when updating non-existent comment")
    void shouldThrowExceptionForNonExistentComment() {
        CommentRequest request = new CommentRequest("New text", 999L);
        assertThatThrownBy(() -> commentService.updateComment(999L, request))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Comment not found");
    }
}
