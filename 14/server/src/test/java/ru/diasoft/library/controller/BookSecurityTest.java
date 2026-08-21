package ru.diasoft.library.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import ru.diasoft.library.config.TestSecurityConfig;
import ru.diasoft.library.security.JwtAuthenticationFilter;
import ru.diasoft.library.service.BookService;
import ru.diasoft.library.service.JwtServiceImpl;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(BookController.class)
@Import(value = {TestSecurityConfig.class, JwtServiceImpl.class})
class BookSecurityTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private JwtAuthenticationFilter jwtAuthenticationFilter;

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
}