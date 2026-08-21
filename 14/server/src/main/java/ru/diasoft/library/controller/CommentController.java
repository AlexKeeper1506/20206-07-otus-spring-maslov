package ru.diasoft.library.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import ru.diasoft.library.dto.request.CommentRequest;
import ru.diasoft.library.dto.response.CommentResponse;
import ru.diasoft.library.service.CommentService;

import java.util.List;

@RestController
@RequestMapping("/api/comments")
public class CommentController {

    private final CommentService commentService;

    public CommentController(CommentService commentService) {
        this.commentService = commentService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAuthority('COMMENT_WRITE')")
    public CommentResponse createComment(@Valid @RequestBody CommentRequest request) {
        return commentService.createComment(request);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('COMMENT_READ')")
    public CommentResponse getComment(@PathVariable Long id) {
        return commentService.getCommentById(id);
    }

    @GetMapping("/book/{bookId}")
    @PreAuthorize("hasAuthority('COMMENT_READ')")
    public List<CommentResponse> getCommentsByBook(@PathVariable Long bookId) {
        return commentService.getCommentsByBookId(bookId);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('COMMENT_WRITE')")
    public CommentResponse updateComment(
            @PathVariable Long id,
            @Valid @RequestBody CommentRequest request
    ) {
        return commentService.updateComment(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasAuthority('COMMENT_DELETE')")
    public void deleteComment(@PathVariable Long id) {
        commentService.deleteComment(id);
    }
}