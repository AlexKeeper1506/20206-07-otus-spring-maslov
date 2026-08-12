package ru.diasoft.library.service;

import ru.diasoft.library.domain.Author;
import ru.diasoft.library.domain.Book;
import ru.diasoft.library.domain.Comment;
import ru.diasoft.library.domain.Genre;

import java.util.List;
import java.util.Optional;
import java.util.Set;

public interface LibraryService {

    Book createBook(String title, String isbn, Integer publicationYear, Set<Long> authorIds, Set<Long> genreIds);

    Optional<Book> getBookById(Long id);

    List<Book> getAllBooks();

    void updateBook(Long id, String title, String isbn, Integer publicationYear, Set<Long> authorIds, Set<Long> genreIds);

    void deleteBook(Long id);

    List<Book> getBooksByAuthor(Long authorId);

    List<Book> getBooksByGenre(Long genreId);

    Author createAuthor(String firstName, String lastName);

    Optional<Author> getAuthorById(Long id);

    List<Author> getAllAuthors();

    List<Author> findAuthorsByLastName(String lastName);

    void updateAuthor(Long id, String firstName, String lastName);

    void deleteAuthor(Long id);

    Genre createGenre(String name);

    Optional<Genre> getGenreById(Long id);

    List<Genre> getAllGenres();

    void updateGenre(Long id, String name);

    void deleteGenre(Long id);

    Comment addComment(Long bookId, String text);

    Optional<Comment> getCommentById(Long id);

    List<Comment> getCommentsByBookId(Long bookId);

    void updateComment(Long id, String text);

    void deleteComment(Long id);
}