package ru.diasoft.library.service;

import ru.diasoft.library.dto.request.CommentRequest;
import ru.diasoft.library.dto.response.CommentResponse;

import java.util.List;

public interface CommentService {

    CommentResponse createComment(CommentRequest request);

    CommentResponse getCommentById(Long id);

    List<CommentResponse> getCommentsByBookId(Long bookId);

    CommentResponse updateComment(Long id, CommentRequest request);

    void deleteComment(Long id);
}