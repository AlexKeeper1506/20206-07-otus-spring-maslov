package ru.diasoft.library.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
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
    public CommentResponse createComment(@Valid @RequestBody CommentRequest request) {
        return commentService.createComment(request);
    }

    @GetMapping("/{id}")
    public CommentResponse getComment(@PathVariable Long id) {
        return commentService.getCommentById(id);
    }

    @GetMapping("/book/{bookId}")
    public List<CommentResponse> getCommentsByBook(@PathVariable Long bookId) {
        return commentService.getCommentsByBookId(bookId);
    }

    @PutMapping("/{id}")
    public CommentResponse updateComment(
            @PathVariable Long id,
            @Valid @RequestBody CommentRequest request
    ) {
        return commentService.updateComment(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteComment(@PathVariable Long id) {
        commentService.deleteComment(id);
    }
}