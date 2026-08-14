package ru.diasoft.library.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.diasoft.library.domain.Book;
import ru.diasoft.library.domain.Comment;
import ru.diasoft.library.exception.EntityNotFoundException;
import ru.diasoft.library.repository.BookRepository;
import ru.diasoft.library.repository.CommentRepository;
import ru.diasoft.library.dto.request.CommentRequest;
import ru.diasoft.library.dto.response.CommentResponse;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class CommentServiceImpl implements CommentService {

    private final CommentRepository commentRepository;
    private final BookRepository bookRepository;

    public CommentServiceImpl(CommentRepository commentRepository, BookRepository bookRepository) {
        this.commentRepository = commentRepository;
        this.bookRepository = bookRepository;
    }

    @Transactional
    public CommentResponse createComment(CommentRequest request) {
        Book book = bookRepository.findBookById(request.getBookId())
                .orElseThrow(() -> new EntityNotFoundException("Book", request.getBookId()));

        Comment comment = new Comment(request.getText(), book);
        Comment savedComment = commentRepository.save(comment);

        // Initialize lazy-loaded book title
        savedComment.getBook().getTitle();

        return CommentResponse.fromEntity(savedComment);
    }

    @Transactional(readOnly = true)
    public CommentResponse getCommentById(Long id) {
        return commentRepository.findByIdWithBook(id)
                .map(CommentResponse::fromEntity)
                .orElseThrow(() -> new EntityNotFoundException("Comment", id));
    }

    @Transactional(readOnly = true)
    public List<CommentResponse> getCommentsByBookId(Long bookId) {
        return commentRepository.findByBookIdOrderByCreatedAtDesc(bookId).stream()
                .map(CommentResponse::fromEntity)
                .collect(Collectors.toList());
    }

    @Transactional
    public CommentResponse updateComment(Long id, CommentRequest request) {
        Comment comment = commentRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Comment", id));

        if (request.getText() != null) {
            comment.setText(request.getText());
        }

        Comment savedComment = commentRepository.save(comment);

        // Initialize lazy-loaded book title
        savedComment.getBook().getTitle();

        return CommentResponse.fromEntity(savedComment);
    }

    @Transactional
    public void deleteComment(Long id) {
        commentRepository.deleteById(id);
    }
}