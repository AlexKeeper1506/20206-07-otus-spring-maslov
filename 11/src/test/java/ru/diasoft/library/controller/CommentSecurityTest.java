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
import ru.diasoft.library.service.CommentService;
import ru.diasoft.library.service.JwtServiceImpl;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(CommentController.class)
@Import(value = {TestSecurityConfig.class, JwtServiceImpl.class})
class CommentSecurityTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    @MockBean
    private CommentService commentService;

    @Test
    void getComment_ShouldReturn401_WhenNotAuthenticated() throws Exception {
        mockMvc.perform(get("/api/comments/1"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser
    void getComment_ShouldReturn200_WhenAuthenticated() throws Exception {
        mockMvc.perform(get("/api/comments/1"))
                .andExpect(status().isOk());
    }

    @Test
    void getCommentsByBook_ShouldReturn401_WhenNotAuthenticated() throws Exception {
        mockMvc.perform(get("/api/comments/book/1"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser
    void getCommentsByBook_ShouldReturn200_WhenAuthenticated() throws Exception {
        mockMvc.perform(get("/api/comments/book/1"))
                .andExpect(status().isOk());
    }
}