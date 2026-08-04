package ru.diasoft.library.shell;

import org.springframework.shell.standard.ShellComponent;
import org.springframework.shell.standard.ShellMethod;
import org.springframework.shell.standard.ShellOption;
import ru.diasoft.library.domain.Author;
import ru.diasoft.library.domain.Book;
import ru.diasoft.library.domain.Comment;
import ru.diasoft.library.domain.Genre;
import ru.diasoft.library.service.LibraryService;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@ShellComponent
public class LibraryCommands {

    private final LibraryService libraryService;

    public LibraryCommands(LibraryService libraryService) {
        this.libraryService = libraryService;
    }

    @ShellMethod(value = "Create a new book", key = "book-create")
    public String createBook(
            @ShellOption(help = "Book title") String title,
            @ShellOption(help = "Book ISBN") String isbn,
            @ShellOption(help = "Publication year") Integer year,
            @ShellOption(help = "Author IDs (comma separated)", defaultValue = "") String authorIds,
            @ShellOption(help = "Genre IDs (comma separated)", defaultValue = "") String genreIds
    ) {
        Set<Long> authorIdSet = parseIds(authorIds);
        Set<Long> genreIdSet = parseIds(genreIds);

        Book book = libraryService.createBook(title, isbn, year, authorIdSet, genreIdSet);
        return formatBook(book);
    }

    @ShellMethod(value = "Get book by ID", key = "book-get")
    public String getBook(@ShellOption(help = "Book ID") Long id) {
        return libraryService.getBookById(id)
                .map(this::formatBook)
                .orElse("Book not found with ID: " + id);
    }

    @ShellMethod(value = "List all books", key = "book-list")
    public String listBooks() {
        return libraryService.getAllBooks().stream()
                .map(this::formatBook)
                .collect(Collectors.joining("\n---\n"));
    }

    @ShellMethod(value = "Update a book", key = "book-update")
    public String updateBook(
            @ShellOption(help = "Book ID") Long id,
            @ShellOption(help = "New title", defaultValue = ShellOption.NULL) String title,
            @ShellOption(help = "New ISBN", defaultValue = ShellOption.NULL) String isbn,
            @ShellOption(help = "New publication year", defaultValue = ShellOption.NULL) Integer year,
            @ShellOption(help = "New author IDs (comma separated)", defaultValue = ShellOption.NULL) String authorIds,
            @ShellOption(help = "New genre IDs (comma separated)", defaultValue = ShellOption.NULL) String genreIds
    ) {
        Set<Long> authorIdSet = authorIds != null ? parseIds(authorIds) : null;
        Set<Long> genreIdSet = genreIds != null ? parseIds(genreIds) : null;

        libraryService.updateBook(id, title, isbn, year, authorIdSet, genreIdSet);
        return getBook(id);
    }

    @ShellMethod(value = "Delete a book", key = "book-delete")
    public String deleteBook(@ShellOption(help = "Book ID") Long id) {
        libraryService.deleteBook(id);
        return "Book deleted successfully";
    }

    @ShellMethod(value = "Find books by author", key = "book-by-author")
    public String booksByAuthor(@ShellOption(help = "Author ID") Long authorId) {
        return libraryService.getBooksByAuthor(authorId).stream()
                .map(this::formatBook)
                .collect(Collectors.joining("\n---\n"));
    }

    @ShellMethod(value = "Find books by genre", key = "book-by-genre")
    public String booksByGenre(@ShellOption(help = "Genre ID") Long genreId) {
        return libraryService.getBooksByGenre(genreId).stream()
                .map(this::formatBook)
                .collect(Collectors.joining("\n---\n"));
    }

    @ShellMethod(value = "Create a new author", key = "author-create")
    public String createAuthor(
            @ShellOption(help = "First name") String firstName,
            @ShellOption(help = "Last name") String lastName
    ) {
        Author author = libraryService.createAuthor(firstName, lastName);
        return formatAuthor(author);
    }

    @ShellMethod(value = "Get author by ID", key = "author-get")
    public String getAuthor(@ShellOption(help = "Author ID") Long id) {
        return libraryService.getAuthorById(id)
                .map(this::formatAuthor)
                .orElse("Author not found with ID: " + id);
    }

    @ShellMethod(value = "List all authors", key = "author-list")
    public String listAuthors() {
        return libraryService.getAllAuthors().stream()
                .map(this::formatAuthor)
                .collect(Collectors.joining("\n"));
    }

    @ShellMethod(value = "Update an author", key = "author-update")
    public String updateAuthor(
            @ShellOption(help = "Author ID") Long id,
            @ShellOption(help = "New first name", defaultValue = ShellOption.NULL) String firstName,
            @ShellOption(help = "New last name", defaultValue = ShellOption.NULL) String lastName
    ) {
        libraryService.updateAuthor(id, firstName, lastName);
        return getAuthor(id);
    }

    @ShellMethod(value = "Delete an author", key = "author-delete")
    public String deleteAuthor(@ShellOption(help = "Author ID") Long id) {
        libraryService.deleteAuthor(id);
        return "Author deleted successfully";
    }

    @ShellMethod(value = "Create a new genre", key = "genre-create")
    public String createGenre(@ShellOption(help = "Genre name") String name) {
        Genre genre = libraryService.createGenre(name);
        return formatGenre(genre);
    }

    @ShellMethod(value = "Get genre by ID", key = "genre-get")
    public String getGenre(@ShellOption(help = "Genre ID") Long id) {
        return libraryService.getGenreById(id)
                .map(this::formatGenre)
                .orElse("Genre not found with ID: " + id);
    }

    @ShellMethod(value = "List all genres", key = "genre-list")
    public String listGenres() {
        return libraryService.getAllGenres().stream()
                .map(this::formatGenre)
                .collect(Collectors.joining("\n"));
    }

    @ShellMethod(value = "Update a genre", key = "genre-update")
    public String updateGenre(
            @ShellOption(help = "Genre ID") Long id,
            @ShellOption(help = "New genre name") String name) {
        libraryService.updateGenre(id, name);
        return getGenre(id);
    }

    @ShellMethod(value = "Delete a genre", key = "genre-delete")
    public String deleteGenre(@ShellOption(help = "Genre ID") Long id) {
        libraryService.deleteGenre(id);
        return "Genre deleted successfully";
    }

    @ShellMethod(value = "Add comment to book", key = "comment-add")
    public String addComment(
            @ShellOption(help = "Book ID") Long bookId,
            @ShellOption(help = "Comment text") String text
    ) {
        Comment comment = libraryService.addComment(bookId, text);
        return formatComment(comment);
    }

    @ShellMethod(value = "Get comment by ID", key = "comment-get")
    public String getComment(@ShellOption(help = "Comment ID") Long id) {
        return libraryService.getCommentById(id)
                .map(this::formatComment)
                .orElse("Comment not found with ID: " + id);
    }

    @ShellMethod(value = "List comments by book", key = "comment-list")
    public String listComments(@ShellOption(help = "Book ID") Long bookId) {
        return libraryService.getCommentsByBookId(bookId).stream()
                .map(this::formatComment)
                .collect(Collectors.joining("\n---\n"));
    }

    @ShellMethod(value = "Update a comment", key = "comment-update")
    public String updateComment(
            @ShellOption(help = "Comment ID") Long id,
            @ShellOption(help = "New comment text") String text
    ) {
        libraryService.updateComment(id, text);
        return getComment(id);
    }

    @ShellMethod(value = "Delete a comment", key = "comment-delete")
    public String deleteComment(@ShellOption(help = "Comment ID") Long id) {
        libraryService.deleteComment(id);
        return "Comment deleted successfully";
    }

    private String formatBook(Book book) {
        StringBuilder sb = new StringBuilder();
        sb.append("ID: ").append(book.getId()).append("\n");
        sb.append("Title: ").append(book.getTitle()).append("\n");
        sb.append("ISBN: ").append(book.getIsbn()).append("\n");
        sb.append("Year: ").append(book.getPublicationYear()).append("\n");
        sb.append("Authors: ").append(book.getAuthors().stream()
                .map(Author::getFullName)
                .collect(Collectors.joining(", "))).append("\n");
        sb.append("Genres: ").append(book.getGenres().stream()
                .map(Genre::getName)
                .collect(Collectors.joining(", "))).append("\n");

        List<Comment> comments = book.getComments();
        sb.append("Comments: ");
        if (comments.isEmpty()) {
            sb.append("none");
        } else {
            sb.append("\n");
            comments.forEach(comment ->
                    sb.append("  - ").append(comment.getText()).append("\n")
            );
        }

        return sb.toString();
    }

    private String formatAuthor(Author author) {
        return String.format("ID: %d, Name: %s %s",
                author.getId(), author.getFirstName(), author.getLastName());
    }

    private String formatGenre(Genre genre) {
        return String.format("ID: %d, Name: %s", genre.getId(), genre.getName());
    }

    private String formatComment(Comment comment) {
        return String.format("ID: %d, Book: %s, Date: %s, Text: %s",
                comment.getId(),
                comment.getBook().getTitle(),
                comment.getCreatedAt(),
                comment.getText());
    }

    private Set<Long> parseIds(String ids) {
        if (ids == null || ids.trim().isEmpty()) {
            return new HashSet<>();
        }

        return Arrays.stream(ids.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .map(Long::parseLong)
                .collect(Collectors.toSet());
    }
}