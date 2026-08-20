package ru.diasoft.library.service;

import ru.diasoft.library.dto.request.BookRequest;
import ru.diasoft.library.dto.response.BookResponse;

import java.util.List;

public interface BookService {

    BookResponse createBook(BookRequest request);

    BookResponse getBookById(Long id);

    List<BookResponse> getAllBooks();

    BookResponse updateBook(Long id, BookRequest request);

    void deleteBook(Long id);

    List<BookResponse> getBooksByAuthor(Long authorId);

    List<BookResponse> getBooksByGenre(Long genreId);
}