package ru.diasoft.library.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.diasoft.library.dao.AuthorDao;
import ru.diasoft.library.dao.BookDao;
import ru.diasoft.library.dao.GenreDao;
import ru.diasoft.library.domain.Author;
import ru.diasoft.library.domain.Book;
import ru.diasoft.library.domain.Genre;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class LibraryService {

    private final BookDao bookDao;
    private final AuthorDao authorDao;
    private final GenreDao genreDao;

    public LibraryService(BookDao bookDao, AuthorDao authorDao, GenreDao genreDao) {
        this.bookDao = bookDao;
        this.authorDao = authorDao;
        this.genreDao = genreDao;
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
                .map(authorDao::findById)
                .filter(Optional::isPresent)
                .map(Optional::get)
                .collect(Collectors.toSet());

        Set<Genre> genres = genreIds.stream()
                .map(genreDao::findById)
                .filter(Optional::isPresent)
                .map(Optional::get)
                .collect(Collectors.toSet());

        book.setAuthors(authors);
        book.setGenres(genres);

        return bookDao.save(book);
    }

    public Optional<Book> getBookById(Long id) {
        return bookDao.findById(id);
    }

    public List<Book> getAllBooks() {
        return bookDao.findAll();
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
        Book book = bookDao.findById(id)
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
                    .map(authorDao::findById)
                    .filter(Optional::isPresent)
                    .map(Optional::get)
                    .collect(Collectors.toSet());

            book.setAuthors(authors);
        }

        if (genreIds != null) {
            Set<Genre> genres = genreIds.stream()
                    .map(genreDao::findById)
                    .filter(Optional::isPresent)
                    .map(Optional::get)
                    .collect(Collectors.toSet());

            book.setGenres(genres);
        }

        bookDao.save(book);
    }

    @Transactional
    public void deleteBook(Long id) {
        bookDao.deleteById(id);
    }

    public List<Book> getBooksByAuthor(Long authorId) {
        return bookDao.findByAuthorId(authorId);
    }

    public List<Book> getBooksByGenre(Long genreId) {
        return bookDao.findByGenreId(genreId);
    }

    public Author createAuthor(String firstName, String lastName) {
        Author author = new Author(firstName, lastName);
        return authorDao.save(author);
    }

    public Optional<Author> getAuthorById(Long id) {
        return authorDao.findById(id);
    }

    public List<Author> getAllAuthors() {
        return authorDao.findAll();
    }

    public List<Author> findAuthorsByLastName(String lastName) {
        return authorDao.findByLastName(lastName);
    }

    @Transactional
    public void updateAuthor(
            Long id,
            String firstName,
            String lastName
    ) {
        Author author = authorDao.findById(id)
                .orElseThrow(() -> new RuntimeException("Author not found with id: " + id));

        if (firstName != null) {
            author.setFirstName(firstName);
        }

        if (lastName != null) {
            author.setLastName(lastName);
        }

        authorDao.save(author);
    }

    @Transactional
    public void deleteAuthor(Long id) {
        authorDao.deleteById(id);
    }

    public Genre createGenre(String name) {
        Genre genre = new Genre(name);
        return genreDao.save(genre);
    }

    public Optional<Genre> getGenreById(Long id) {
        return genreDao.findById(id);
    }

    public List<Genre> getAllGenres() {
        return genreDao.findAll();
    }

    @Transactional
    public void updateGenre(Long id, String name) {
        Genre genre = genreDao.findById(id)
                .orElseThrow(() -> new RuntimeException("Genre not found with id: " + id));

        if (name != null) {
            genre.setName(name);
        }

        genreDao.save(genre);
    }

    @Transactional
    public void deleteGenre(Long id) {
        genreDao.deleteById(id);
    }
}