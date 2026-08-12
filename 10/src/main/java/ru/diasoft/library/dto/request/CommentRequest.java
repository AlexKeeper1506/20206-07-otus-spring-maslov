package ru.diasoft.library.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class CommentRequest {

    @NotBlank(message = "Text is required")
    private String text;

    @NotNull(message = "Book ID is required")
    private Long bookId;

    public CommentRequest() {}

    public CommentRequest(String text, Long bookId) {
        this.text = text;
        this.bookId = bookId;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    public Long getBookId() {
        return bookId;
    }

    public void setBookId(Long bookId) {
        this.bookId = bookId;
    }
}
