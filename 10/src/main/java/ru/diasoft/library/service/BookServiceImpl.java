package ru.diasoft.library.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.diasoft.library.domain.Author;
import ru.diasoft.library.domain.Book;
import ru.diasoft.library.domain.Comment;
import ru.diasoft.library.domain.Genre;
import ru.diasoft.library.exception.EntityNotFoundException;
import ru.diasoft.library.repository.AuthorRepository;
import ru.diasoft.library.repository.BookRepository;
import ru.diasoft.library.repository.CommentRepository;
import ru.diasoft.library.repository.GenreRepository;
import ru.diasoft.library.dto.request.BookRequest;
import ru.diasoft.library.dto.response.BookResponse;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class BookServiceImpl implements BookService {

    private final BookRepository bookRepository;
    private final AuthorRepository authorRepository;
    private final GenreRepository genreRepository;
    private final CommentRepository commentRepository;

    public BookServiceImpl(
            BookRepository bookRepository,
            AuthorRepository authorRepository,
            GenreRepository genreRepository,
            CommentRepository commentRepository
    ) {
        this.bookRepository = bookRepository;
        this.authorRepository = authorRepository;
        this.genreRepository = genreRepository;
        this.commentRepository = commentRepository;
    }

    @Transactional
    public BookResponse createBook(BookRequest request) {
        Book book = new Book(request.getTitle(), request.getIsbn(), request.getPublicationYear());
        book.setAuthors(request.getAuthorIds() != null ? getAuthors(request.getAuthorIds()) : new HashSet<>());
        book.setGenres(request.getGenreIds() != null ? getGenres(request.getGenreIds()) : new HashSet<>());
        Book savedBook = bookRepository.save(book);
        return BookResponse.fromEntity(savedBook);
    }

    @Transactional(readOnly = true)
    public BookResponse getBookById(Long id) {
        Book book = bookRepository.findBookById(id)
                .orElseThrow(() -> new EntityNotFoundException("Book", id));

        List<Comment> comments = commentRepository.findByBookIdOrderByCreatedAtDesc(book.getId());
        book.setComments(comments);

        return BookResponse.fromEntity(book);
    }

    @Transactional(readOnly = true)
    public List<BookResponse> getAllBooks() {
        List<Book> books = bookRepository.findAllByOrderByTitleAsc();
        if (!books.isEmpty()) {
            List<Long> bookIds = books.stream()
                    .map(Book::getId)
                    .collect(Collectors.toList());

            List<Comment> allComments = commentRepository.findByBookIdIn(bookIds);
            Map<Long, List<Comment>> commentsByBookId = allComments.stream()
                    .collect(Collectors.groupingBy(comment -> comment.getBook().getId()));

            books.forEach(book -> {
                List<Comment> bookComments = commentsByBookId.getOrDefault(book.getId(), new ArrayList<>());
                book.setComments(bookComments);
            });
        }

        return books.stream()
                .map(BookResponse::fromEntity)
                .collect(Collectors.toList());
    }

    @Transactional
    public BookResponse updateBook(Long id, BookRequest request) {
        Book book = bookRepository.findBookById(id)
                .orElseThrow(() -> new EntityNotFoundException("Book", id));

        if (request.getTitle() != null) {
            book.setTitle(request.getTitle());
        }

        if (request.getIsbn() != null) {
            book.setIsbn(request.getIsbn());
        }

        if (request.getPublicationYear() != null) {
            book.setPublicationYear(request.getPublicationYear());
        }

        if (request.getAuthorIds() != null) {
            Set<Author> authors = getAuthors(request.getAuthorIds());
            book.setAuthors(authors);
        }

        if (request.getGenreIds() != null) {
            Set<Genre> genres = getGenres(request.getGenreIds());
            book.setGenres(genres);
        }

        Book savedBook = bookRepository.save(book);
        return getBookById(savedBook.getId());
    }

    @Transactional
    public void deleteBook(Long id) {
        bookRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public List<BookResponse> getBooksByAuthor(Long authorId) {
        List<Book> books = bookRepository.findByAuthorId(authorId);
        loadCommentsForBooks(books);
        return books.stream()
                .map(BookResponse::fromEntity)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<BookResponse> getBooksByGenre(Long genreId) {
        List<Book> books = bookRepository.findByGenreId(genreId);
        loadCommentsForBooks(books);
        return books.stream()
                .map(BookResponse::fromEntity)
                .collect(Collectors.toList());
    }

    private Set<Author> getAuthors(Set<Long> authorIds) {
        return authorIds.stream()
                .map(id -> authorRepository.findById(id)
                        .orElseThrow(() -> new EntityNotFoundException("Author", id)))
                .collect(Collectors.toSet());
    }

    private Set<Genre> getGenres(Set<Long> genreIds) {
        return genreIds.stream()
                .map(id -> genreRepository.findById(id)
                        .orElseThrow(() -> new EntityNotFoundException("Genre", id)))
                .collect(Collectors.toSet());
    }

    private void loadCommentsForBooks(List<Book> books) {
        if (!books.isEmpty()) {
            List<Long> bookIds = books.stream()
                    .map(Book::getId)
                    .collect(Collectors.toList());

            List<Comment> allComments = commentRepository.findByBookIdIn(bookIds);
            Map<Long, List<Comment>> commentsByBookId = allComments.stream()
                    .collect(Collectors.groupingBy(comment -> comment.getBook().getId()));

            books.forEach(book -> {
                List<Comment> bookComments = commentsByBookId.getOrDefault(book.getId(), new ArrayList<>());
                book.setComments(bookComments);
            });
        }
    }
}