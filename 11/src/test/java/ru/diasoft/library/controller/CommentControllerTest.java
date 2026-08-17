package ru.diasoft.library.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import ru.diasoft.library.config.TestSecurityConfig;
import ru.diasoft.library.dto.request.CommentRequest;
import ru.diasoft.library.dto.response.CommentResponse;
import ru.diasoft.library.exception.EntityNotFoundException;
import ru.diasoft.library.service.CommentService;
import ru.diasoft.library.service.JwtServiceImpl;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(CommentController.class)
@Import(value = {TestSecurityConfig.class, JwtServiceImpl.class})
@AutoConfigureMockMvc(addFilters = false)
class CommentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private CommentService commentService;

    @Test
    @WithMockUser(authorities = "COMMENT_READ")
    void getComment_ShouldReturn200_WhenAuthenticated() throws Exception {
        mockMvc.perform(get("/api/comments/1"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(authorities = "COMMENT_READ")
    void getCommentsByBook_ShouldReturn200_WhenAuthenticated() throws Exception {
        mockMvc.perform(get("/api/comments/book/1"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(authorities = "COMMENT_WRITE")
    void createComment_ShouldReturnCreatedComment() throws Exception {
        CommentRequest request = createCommentRequest();
        CommentResponse response = createCommentResponse();

        when(commentService.createComment(any(CommentRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/comments")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.text").value("Great book!"))
                .andExpect(jsonPath("$.bookId").value(1))
                .andExpect(jsonPath("$.bookTitle").value("Test Book"))
                .andExpect(jsonPath("$.createdAt").exists());
    }

    @Test
    @WithMockUser(authorities = "COMMENT_WRITE")
    void createComment_ShouldReturn400_WhenValidationFails() throws Exception {
        CommentRequest request = new CommentRequest();
        // Missing required fields

        mockMvc.perform(post("/api/comments")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.errors").isNotEmpty())
                .andExpect(jsonPath("$.errors.text").value("Text is required"))
                .andExpect(jsonPath("$.errors.bookId").value("Book ID is required"))
                .andExpect(jsonPath("$.timestamp").exists());
    }

    @Test
    @WithMockUser(authorities = "COMMENT_WRITE")
    void createComment_ShouldReturn404_WhenBookNotFound() throws Exception {
        CommentRequest request = createCommentRequest();
        request.setBookId(999L);

        when(commentService.createComment(any(CommentRequest.class)))
                .thenThrow(new EntityNotFoundException("Book", 999L));

        mockMvc.perform(post("/api/comments")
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
    @WithMockUser(authorities = "COMMENT_READ")
    void getComment_ShouldReturnComment_WhenExists() throws Exception {
        CommentResponse response = createCommentResponse();
        when(commentService.getCommentById(1L)).thenReturn(response);

        mockMvc.perform(get("/api/comments/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.text").value("Great book!"))
                .andExpect(jsonPath("$.bookId").value(1))
                .andExpect(jsonPath("$.bookTitle").value("Test Book"))
                .andExpect(jsonPath("$.createdAt").exists());
    }

    @Test
    @WithMockUser(authorities = "COMMENT_READ")
    void getComment_ShouldReturn404_WhenNotExists() throws Exception {
        when(commentService.getCommentById(999L))
                .thenThrow(new EntityNotFoundException("Comment", 999L));

        mockMvc.perform(get("/api/comments/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Comment not found with id: 999"))
                .andExpect(jsonPath("$.timestamp").exists())
                .andExpect(jsonPath("$.errors").doesNotExist());
    }

    @Test
    @WithMockUser(authorities = "COMMENT_READ")
    void getCommentsByBook_ShouldReturnComments() throws Exception {
        List<CommentResponse> comments = Arrays.asList(
                createCommentResponse(),
                createAnotherCommentResponse()
        );
        when(commentService.getCommentsByBookId(1L)).thenReturn(comments);

        mockMvc.perform(get("/api/comments/book/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].text").value("Great book!"))
                .andExpect(jsonPath("$[1].id").value(2))
                .andExpect(jsonPath("$[1].text").value("Awesome read!"));
    }

    @Test
    @WithMockUser(authorities = "COMMENT_READ")
    void getCommentsByBook_ShouldReturnEmptyList() throws Exception {
        when(commentService.getCommentsByBookId(1L)).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/api/comments/book/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    @WithMockUser(authorities = "COMMENT_WRITE")
    void updateComment_ShouldReturnUpdatedComment() throws Exception {
        CommentRequest request = createCommentRequest();
        request.setText("Updated comment");

        CommentResponse response = createCommentResponse();
        response.setText("Updated comment");

        when(commentService.updateComment(eq(1L), any(CommentRequest.class))).thenReturn(response);

        mockMvc.perform(put("/api/comments/1")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.text").value("Updated comment"))
                .andExpect(jsonPath("$.bookId").value(1))
                .andExpect(jsonPath("$.bookTitle").value("Test Book"));
    }

    @Test
    @WithMockUser(authorities = "COMMENT_WRITE")
    void updateComment_ShouldReturn404_WhenCommentNotFound() throws Exception {
        CommentRequest request = createCommentRequest();

        when(commentService.updateComment(eq(999L), any(CommentRequest.class)))
                .thenThrow(new EntityNotFoundException("Comment", 999L));

        mockMvc.perform(put("/api/comments/999")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Comment not found with id: 999"))
                .andExpect(jsonPath("$.timestamp").exists())
                .andExpect(jsonPath("$.errors").doesNotExist());
    }

    @Test
    @WithMockUser(authorities = "COMMENT_WRITE")
    void updateComment_ShouldReturn400_WhenValidationFails() throws Exception {
        CommentRequest request = new CommentRequest();
        // Missing required field

        mockMvc.perform(put("/api/comments/1")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.errors").isNotEmpty())
                .andExpect(jsonPath("$.errors.text").value("Text is required"))
                .andExpect(jsonPath("$.timestamp").exists());
    }

    @Test
    @WithMockUser(authorities = "COMMENT_DELETE")
    void deleteComment_ShouldReturnNoContent() throws Exception {
        mockMvc.perform(delete("/api/comments/1")
                        .with(csrf()))
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));
    }

    private CommentRequest createCommentRequest() {
        CommentRequest request = new CommentRequest();
        request.setText("Great book!");
        request.setBookId(1L);
        return request;
    }

    private CommentResponse createCommentResponse() {
        CommentResponse response = new CommentResponse();
        response.setId(1L);
        response.setText("Great book!");
        response.setBookId(1L);
        response.setBookTitle("Test Book");
        response.setCreatedAt(LocalDateTime.now());
        return response;
    }

    private CommentResponse createAnotherCommentResponse() {
        CommentResponse response = new CommentResponse();
        response.setId(2L);
        response.setText("Awesome read!");
        response.setBookId(1L);
        response.setBookTitle("Test Book");
        response.setCreatedAt(LocalDateTime.now());
        return response;
    }
}