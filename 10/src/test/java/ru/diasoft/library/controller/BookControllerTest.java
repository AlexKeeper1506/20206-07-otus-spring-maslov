package ru.diasoft.library.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import ru.diasoft.library.config.TestSecurityConfig;
import ru.diasoft.library.dto.general.AuthorDto;
import ru.diasoft.library.dto.general.CommentDto;
import ru.diasoft.library.dto.general.GenreDto;
import ru.diasoft.library.dto.request.BookRequest;
import ru.diasoft.library.dto.response.BookResponse;
import ru.diasoft.library.exception.EntityNotFoundException;
import ru.diasoft.library.service.BookService;

import java.time.LocalDateTime;
import java.util.*;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.contains;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(BookController.class)
@Import(TestSecurityConfig.class)
class BookControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private BookService bookService;

    @Test
    void getBooks_ShouldReturn401_WhenNotAuthenticated() throws Exception {
        mockMvc.perform(get("/api/books"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser
    void getBooks_ShouldReturn200_WhenAuthenticated() throws Exception {
        mockMvc.perform(get("/api/books"))
                .andExpect(status().isOk());
    }

    @Test
    void getBookById_ShouldReturn401_WhenNotAuthenticated() throws Exception {
        mockMvc.perform(get("/api/books/1"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser
    void getBookById_ShouldReturn200_WhenAuthenticated() throws Exception {
        mockMvc.perform(get("/api/books/1"))
                .andExpect(status().isOk());
    }

    @Test
    void getBooksByAuthor_ShouldReturn401_WhenNotAuthenticated() throws Exception {
        mockMvc.perform(get("/api/books/author/1"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser
    void getBooksByAuthor_ShouldReturn200_WhenAuthenticated() throws Exception {
        mockMvc.perform(get("/api/books/author/1"))
                .andExpect(status().isOk());
    }

    @Test
    void getBooksByGenre_ShouldReturn401_WhenNotAuthenticated() throws Exception {
        mockMvc.perform(get("/api/books/genre/1"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser
    void getBooksByGenre_ShouldReturn200_WhenAuthenticated() throws Exception {
        mockMvc.perform(get("/api/books/genre/1"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser
    void createBook_ShouldReturnCreatedBook() throws Exception {
        BookRequest request = createBookRequest();
        BookResponse response = createBookResponse();

        when(bookService.createBook(any(BookRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/books")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("Test Book"))
                .andExpect(jsonPath("$.isbn").value("123-456-789"))
                .andExpect(jsonPath("$.publicationYear").value(2024))
                .andExpect(jsonPath("$.authors", hasSize(1)))
                .andExpect(jsonPath("$.authors[0].id").value(1))
                .andExpect(jsonPath("$.authors[0].firstName").value("John"))
                .andExpect(jsonPath("$.authors[0].lastName").value("Doe"))
                .andExpect(jsonPath("$.genres", hasSize(1)))
                .andExpect(jsonPath("$.genres[0].id").value(1))
                .andExpect(jsonPath("$.genres[0].name").value("Programming"))
                .andExpect(jsonPath("$.comments", hasSize(1)))
                .andExpect(jsonPath("$.comments[0].id").value(1))
                .andExpect(jsonPath("$.comments[0].text").value("Great book!"))
                .andExpect(jsonPath("$.comments[0].createdAt").exists());
    }

    @Test
    @WithMockUser
    void createBook_ShouldReturn400_WhenValidationFails() throws Exception {
        BookRequest request = new BookRequest();
        // Missing required fields

        mockMvc.perform(post("/api/books")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.errors").isNotEmpty())
                .andExpect(jsonPath("$.errors.title").value("Title is required"))
                .andExpect(jsonPath("$.errors.isbn").value("ISBN is required"))
                .andExpect(jsonPath("$.timestamp").exists());
    }

    @Test
    @WithMockUser
    void getBook_ShouldReturnBook_WhenExists() throws Exception {
        BookResponse response = createBookResponse();
        when(bookService.getBookById(1L)).thenReturn(response);

        mockMvc.perform(get("/api/books/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("Test Book"))
                .andExpect(jsonPath("$.isbn").value("123-456-789"))
                .andExpect(jsonPath("$.publicationYear").value(2024))
                .andExpect(jsonPath("$.authors", hasSize(1)))
                .andExpect(jsonPath("$.authors[0].id").value(1))
                .andExpect(jsonPath("$.authors[0].firstName").value("John"))
                .andExpect(jsonPath("$.authors[0].lastName").value("Doe"))
                .andExpect(jsonPath("$.genres", hasSize(1)))
                .andExpect(jsonPath("$.genres[0].id").value(1))
                .andExpect(jsonPath("$.genres[0].name").value("Programming"))
                .andExpect(jsonPath("$.comments", hasSize(1)))
                .andExpect(jsonPath("$.comments[0].id").value(1))
                .andExpect(jsonPath("$.comments[0].text").value("Great book!"))
                .andExpect(jsonPath("$.comments[0].createdAt").exists());
    }

    @Test
    @WithMockUser
    void getBook_ShouldReturn404_WhenNotExists() throws Exception {
        when(bookService.getBookById(999L))
                .thenThrow(new EntityNotFoundException("Book", 999L));

        mockMvc.perform(get("/api/books/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Book not found with id: 999"))
                .andExpect(jsonPath("$.timestamp").exists())
                .andExpect(jsonPath("$.errors").doesNotExist());
    }

    @Test
    @WithMockUser
    void getAllBooks_ShouldReturnList() throws Exception {
        List<BookResponse> books = Arrays.asList(createBookResponse(), createAnotherBookResponse());
        when(bookService.getAllBooks()).thenReturn(books);

        mockMvc.perform(get("/api/books"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                // First book
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].title").value("Test Book"))
                .andExpect(jsonPath("$[0].isbn").value("123-456-789"))
                .andExpect(jsonPath("$[0].publicationYear").value(2024))
                .andExpect(jsonPath("$[0].authors", hasSize(1)))
                .andExpect(jsonPath("$[0].authors[?(@.id == 1)].firstName", contains("John")))
                .andExpect(jsonPath("$[0].authors[?(@.id == 1)].lastName", contains("Doe")))
                .andExpect(jsonPath("$[0].genres", hasSize(1)))
                .andExpect(jsonPath("$[0].genres[?(@.id == 1)].name", contains("Programming")))
                .andExpect(jsonPath("$[0].comments", hasSize(1)))
                .andExpect(jsonPath("$[0].comments[0].text").value("Great book!"))
                // Second book
                .andExpect(jsonPath("$[1].id").value(2))
                .andExpect(jsonPath("$[1].title").value("Another Book"))
                .andExpect(jsonPath("$[1].isbn").value("987-654-321"))
                .andExpect(jsonPath("$[1].publicationYear").value(2023))
                .andExpect(jsonPath("$[1].authors", hasSize(2)))
                .andExpect(jsonPath("$[1].authors[?(@.id == 2)].firstName", contains("Jane")))
                .andExpect(jsonPath("$[1].authors[?(@.id == 2)].lastName", contains("Smith")))
                .andExpect(jsonPath("$[1].authors[?(@.id == 3)].firstName", contains("Bob")))
                .andExpect(jsonPath("$[1].authors[?(@.id == 3)].lastName", contains("Johnson")))
                .andExpect(jsonPath("$[1].genres", hasSize(2)))
                .andExpect(jsonPath("$[1].genres[?(@.id == 2)].name", contains("Software Design")))
                .andExpect(jsonPath("$[1].genres[?(@.id == 3)].name", contains("Java")))
                .andExpect(jsonPath("$[1].comments", hasSize(0)));
    }

    @Test
    @WithMockUser
    void getAllBooks_ShouldReturnEmptyList() throws Exception {
        when(bookService.getAllBooks()).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/api/books"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    @WithMockUser
    void updateBook_ShouldReturnUpdatedBook() throws Exception {
        BookRequest request = createBookRequest();
        request.setTitle("Updated Book");

        BookResponse response = createBookResponse();
        response.setTitle("Updated Book");

        when(bookService.updateBook(eq(1L), any(BookRequest.class))).thenReturn(response);

        mockMvc.perform(put("/api/books/1")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("Updated Book"))
                .andExpect(jsonPath("$.isbn").value("123-456-789"))
                .andExpect(jsonPath("$.publicationYear").value(2024))
                .andExpect(jsonPath("$.authors", hasSize(1)))
                .andExpect(jsonPath("$.authors[0].id").value(1))
                .andExpect(jsonPath("$.authors[0].firstName").value("John"))
                .andExpect(jsonPath("$.authors[0].lastName").value("Doe"))
                .andExpect(jsonPath("$.genres", hasSize(1)))
                .andExpect(jsonPath("$.genres[0].id").value(1))
                .andExpect(jsonPath("$.genres[0].name").value("Programming"))
                .andExpect(jsonPath("$.comments", hasSize(1)));
    }

    @Test
    @WithMockUser
    void updateBook_ShouldReturn404_WhenBookNotFound() throws Exception {
        BookRequest request = createBookRequest();

        when(bookService.updateBook(eq(999L), any(BookRequest.class)))
                .thenThrow(new EntityNotFoundException("Book", 999L));

        mockMvc.perform(put("/api/books/999")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Book not found with id: 999"))
                .andExpect(jsonPath("$.timestamp").exists())
                .andExpect(jsonPath("$.errors").doesNotExist());
    }

    @Test
    @WithMockUser
    void updateBook_ShouldReturn400_WhenValidationFails() throws Exception {
        BookRequest request = new BookRequest();
        // Missing required fields

        mockMvc.perform(put("/api/books/1")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.errors").isNotEmpty())
                .andExpect(jsonPath("$.errors.title").value("Title is required"))
                .andExpect(jsonPath("$.errors.isbn").value("ISBN is required"))
                .andExpect(jsonPath("$.timestamp").exists());
    }

    @Test
    @WithMockUser
    void deleteBook_ShouldReturnNoContent() throws Exception {
        mockMvc.perform(delete("/api/books/1")
                        .with(csrf()))
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));
    }

    @Test
    @WithMockUser
    void getBooksByAuthor_ShouldReturnBooks() throws Exception {
        List<BookResponse> books = Arrays.asList(createBookResponse());
        when(bookService.getBooksByAuthor(1L)).thenReturn(books);

        mockMvc.perform(get("/api/books/author/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].title").value("Test Book"))
                .andExpect(jsonPath("$[0].authors", hasSize(1)))
                .andExpect(jsonPath("$[0].authors[0].id").value(1))
                .andExpect(jsonPath("$[0].authors[0].firstName").value("John"))
                .andExpect(jsonPath("$[0].authors[0].lastName").value("Doe"))
                .andExpect(jsonPath("$[0].genres", hasSize(1)))
                .andExpect(jsonPath("$[0].genres[0].name").value("Programming"))
                .andExpect(jsonPath("$[0].comments", hasSize(1)));
    }

    @Test
    @WithMockUser
    void getBooksByAuthor_ShouldReturnEmptyList_WhenNoBooks() throws Exception {
        when(bookService.getBooksByAuthor(999L)).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/api/books/author/999"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    @WithMockUser
    void getBooksByGenre_ShouldReturnBooks() throws Exception {
        List<BookResponse> books = Arrays.asList(createBookResponse());
        when(bookService.getBooksByGenre(1L)).thenReturn(books);

        mockMvc.perform(get("/api/books/genre/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].title").value("Test Book"))
                .andExpect(jsonPath("$[0].authors", hasSize(1)))
                .andExpect(jsonPath("$[0].authors[0].id").value(1))
                .andExpect(jsonPath("$[0].authors[0].firstName").value("John"))
                .andExpect(jsonPath("$[0].authors[0].lastName").value("Doe"))
                .andExpect(jsonPath("$[0].genres", hasSize(1)))
                .andExpect(jsonPath("$[0].genres[0].name").value("Programming"))
                .andExpect(jsonPath("$[0].comments", hasSize(1)));
    }

    @Test
    @WithMockUser
    void getBooksByGenre_ShouldReturnEmptyList_WhenNoBooks() throws Exception {
        when(bookService.getBooksByGenre(999L)).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/api/books/genre/999"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    private BookRequest createBookRequest() {
        BookRequest request = new BookRequest();
        request.setTitle("Test Book");
        request.setIsbn("123-456-789");
        request.setPublicationYear(2024);
        request.setAuthorIds(new HashSet<>(Arrays.asList(1L)));
        request.setGenreIds(new HashSet<>(Arrays.asList(1L)));
        return request;
    }

    private BookResponse createBookResponse() {
        BookResponse response = new BookResponse();
        response.setId(1L);
        response.setTitle("Test Book");
        response.setIsbn("123-456-789");
        response.setPublicationYear(2024);

        AuthorDto author = new AuthorDto();
        author.setId(1L);
        author.setFirstName("John");
        author.setLastName("Doe");
        response.setAuthors(new HashSet<>(Arrays.asList(author)));

        GenreDto genre = new GenreDto();
        genre.setId(1L);
        genre.setName("Programming");
        response.setGenres(new HashSet<>(Arrays.asList(genre)));

        CommentDto comment = new CommentDto();
        comment.setId(1L);
        comment.setText("Great book!");
        comment.setCreatedAt(LocalDateTime.now());
        response.setComments(Arrays.asList(comment));

        return response;
    }

    private BookResponse createAnotherBookResponse() {
        BookResponse response = new BookResponse();
        response.setId(2L);
        response.setTitle("Another Book");
        response.setIsbn("987-654-321");
        response.setPublicationYear(2023);

        AuthorDto author1 = new AuthorDto();
        author1.setId(2L);
        author1.setFirstName("Jane");
        author1.setLastName("Smith");

        AuthorDto author2 = new AuthorDto();
        author2.setId(3L);
        author2.setFirstName("Bob");
        author2.setLastName("Johnson");

        response.setAuthors(new HashSet<>(Arrays.asList(author1, author2)));

        GenreDto genre1 = new GenreDto();
        genre1.setId(2L);
        genre1.setName("Software Design");

        GenreDto genre2 = new GenreDto();
        genre2.setId(3L);
        genre2.setName("Java");

        response.setGenres(new HashSet<>(Arrays.asList(genre1, genre2)));

        response.setComments(Collections.emptyList());

        return response;
    }
}