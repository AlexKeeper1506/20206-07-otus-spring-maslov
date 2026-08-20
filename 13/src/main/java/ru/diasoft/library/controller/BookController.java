package ru.diasoft.library.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import ru.diasoft.library.dto.request.BookRequest;
import ru.diasoft.library.dto.response.BookResponse;
import ru.diasoft.library.service.BookService;

import java.util.List;

@RestController
@RequestMapping("/api/books")
public class BookController {

    private final BookService bookService;

    public BookController(BookService bookService) {
        this.bookService = bookService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAuthority('BOOK_WRITE')")
    public BookResponse createBook(@Valid @RequestBody BookRequest request) {
        return bookService.createBook(request);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('BOOK_READ')")
    public BookResponse getBook(@PathVariable Long id) {
        return bookService.getBookById(id);
    }

    @GetMapping
    @PreAuthorize("hasAuthority('BOOK_READ')")
    public List<BookResponse> getAllBooks() {
        return bookService.getAllBooks();
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('BOOK_WRITE')")
    public BookResponse updateBook(
            @PathVariable Long id,
            @Valid @RequestBody BookRequest request
    ) {
        return bookService.updateBook(id, request);
    }

    @GetMapping("/author/{authorId}")
    @PreAuthorize("hasAuthority('BOOK_READ')")
    public List<BookResponse> getBooksByAuthor(@PathVariable Long authorId) {
        return bookService.getBooksByAuthor(authorId);
    }

    @GetMapping("/genre/{genreId}")
    @PreAuthorize("hasAuthority('BOOK_READ')")
    public List<BookResponse> getBooksByGenre(@PathVariable Long genreId) {
        return bookService.getBooksByGenre(genreId);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasAuthority('BOOK_DELETE')")
    public void deleteBook(@PathVariable Long id) {
        bookService.deleteBook(id);
    }
}