package ru.diasoft.library.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.diasoft.library.domain.Author;
import ru.diasoft.library.domain.Book;
import ru.diasoft.library.domain.Comment;
import ru.diasoft.library.domain.Genre;
import ru.diasoft.library.repository.AuthorRepository;
import ru.diasoft.library.repository.BookRepository;
import ru.diasoft.library.repository.CommentRepository;
import ru.diasoft.library.repository.GenreRepository;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class LibraryServiceImpl implements LibraryService {

    private final BookRepository bookRepository;
    private final AuthorRepository authorRepository;
    private final GenreRepository genreRepository;
    private final CommentRepository commentRepository;

    public LibraryServiceImpl(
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
    public Book createBook(
            String title,
            String isbn,
            Integer publicationYear,
            Set<Long> authorIds,
            Set<Long> genreIds
    ) {
        Book book = new Book(title, isbn, publicationYear);

        Set<Author> authors = authorIds.stream()
                .map(authorRepository::findById)
                .filter(Optional::isPresent)
                .map(Optional::get)
                .collect(Collectors.toSet());

        Set<Genre> genres = genreIds.stream()
                .map(genreRepository::findById)
                .filter(Optional::isPresent)
                .map(Optional::get)
                .collect(Collectors.toSet());

        book.setAuthors(authors);
        book.setGenres(genres);

        return bookRepository.save(book);
    }

    @Transactional(readOnly = true)
    public Optional<Book> getBookById(Long id) {
        Optional<Book> bookOpt = bookRepository.findById(id);
        bookOpt.ifPresent(book -> {
            List<Comment> comments = commentRepository.findByBookIdOrderByCreatedAtDesc(book.getId());
            book.setComments(comments);
        });
        return bookOpt;
    }

    @Transactional(readOnly = true)
    public List<Book> getAllBooks() {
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

        return books;
    }

    @Transactional
    public void updateBook(
            Long id,
            String title,
            String isbn,
            Integer publicationYear,
            Set<Long> authorIds,
            Set<Long> genreIds
    ) {
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Book not found with id: " + id));

        if (title != null) {
            book.setTitle(title);
        }

        if (isbn != null) {
            book.setIsbn(isbn);
        }

        if (publicationYear != null) {
            book.setPublicationYear(publicationYear);
        }

        if (authorIds != null) {
            Set<Author> authors = authorIds.stream()
                    .map(authorRepository::findById)
                    .filter(Optional::isPresent)
                    .map(Optional::get)
                    .collect(Collectors.toSet());

            book.setAuthors(authors);
        }

        if (genreIds != null) {
            Set<Genre> genres = genreIds.stream()
                    .map(genreRepository::findById)
                    .filter(Optional::isPresent)
                    .map(Optional::get)
                    .collect(Collectors.toSet());

            book.setGenres(genres);
        }

        bookRepository.save(book);
    }

    @Transactional
    public void deleteBook(Long id) {
        bookRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public List<Book> getBooksByAuthor(Long authorId) {
        List<Book> books = bookRepository.findByAuthorId(authorId);
        loadCommentsForBooks(books);
        return books;
    }

    @Transactional(readOnly = true)
    public List<Book> getBooksByGenre(Long genreId) {
        List<Book> books = bookRepository.findByGenreId(genreId);
        loadCommentsForBooks(books);
        return books;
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

    @Transactional
    public Author createAuthor(String firstName, String lastName) {
        Author author = new Author(firstName, lastName);
        return authorRepository.save(author);
    }

    @Transactional(readOnly = true)
    public Optional<Author> getAuthorById(Long id) {
        return authorRepository.findById(id);
    }

    @Transactional(readOnly = true)
    public List<Author> getAllAuthors() {
        return authorRepository.findAllByOrderByLastNameAscFirstNameAsc();
    }

    @Transactional(readOnly = true)
    public List<Author> findAuthorsByLastName(String lastName) {
        return authorRepository.findByLastNameContainingIgnoreCase(lastName);
    }

    @Transactional
    public void updateAuthor(Long id, String firstName, String lastName) {
        Author author = authorRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Author not found with id: " + id));

        if (firstName != null) {
            author.setFirstName(firstName);
        }

        if (lastName != null) {
            author.setLastName(lastName);
        }

        authorRepository.save(author);
    }

    @Transactional
    public void deleteAuthor(Long id) {
        authorRepository.deleteById(id);
    }

    @Transactional
    public Genre createGenre(String name) {
        Genre genre = new Genre(name);
        return genreRepository.save(genre);
    }

    @Transactional(readOnly = true)
    public Optional<Genre> getGenreById(Long id) {
        return genreRepository.findById(id);
    }

    @Transactional(readOnly = true)
    public List<Genre> getAllGenres() {
        return genreRepository.findAll();
    }

    @Transactional
    public void updateGenre(Long id, String name) {
        Genre genre = genreRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Genre not found with id: " + id));

        if (name != null) {
            genre.setName(name);
        }

        genreRepository.save(genre);
    }

    @Transactional
    public void deleteGenre(Long id) {
        genreRepository.deleteById(id);
    }

    @Transactional
    public Comment addComment(Long bookId, String text) {
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new RuntimeException("Book not found with id: " + bookId));

        Comment comment = new Comment(text, book);
        Comment savedComment = commentRepository.save(comment);

        savedComment.getBook().getTitle();
        return savedComment;
    }

    @Transactional(readOnly = true)
    public Optional<Comment> getCommentById(Long id) {
        return commentRepository.findByIdWithBook(id);
    }

    @Transactional(readOnly = true)
    public List<Comment> getCommentsByBookId(Long bookId) {
        return commentRepository.findByBookIdOrderByCreatedAtDesc(bookId);
    }

    @Transactional
    public void updateComment(Long id, String text) {
        Comment comment = commentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Comment not found with id: " + id));

        if (text != null) {
            comment.setText(text);
        }

        commentRepository.save(comment);
    }

    @Transactional
    public void deleteComment(Long id) {
        commentRepository.deleteById(id);
    }
}