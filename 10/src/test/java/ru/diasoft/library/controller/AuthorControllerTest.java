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
import ru.diasoft.library.dto.request.AuthorRequest;
import ru.diasoft.library.dto.response.AuthorResponse;
import ru.diasoft.library.exception.EntityNotFoundException;
import ru.diasoft.library.service.AuthorService;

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

@WebMvcTest(AuthorController.class)
@Import(TestSecurityConfig.class)
class AuthorControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private AuthorService authorService;

    @Test
    void getAuthors_ShouldReturn401_WhenNotAuthenticated() throws Exception {
        mockMvc.perform(get("/api/authors"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser
    void getAuthors_ShouldReturn200_WhenAuthenticated() throws Exception {
        mockMvc.perform(get("/api/authors"))
                .andExpect(status().isOk());
    }

    @Test
    void getAuthorById_ShouldReturn401_WhenNotAuthenticated() throws Exception {
        mockMvc.perform(get("/api/authors/1"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser
    void getAuthorById_ShouldReturn200_WhenAuthenticated() throws Exception {
        mockMvc.perform(get("/api/authors/1"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser
    void createAuthor_ShouldReturnCreatedAuthor() throws Exception {
        AuthorRequest request = createAuthorRequest();
        AuthorResponse response = createAuthorResponse();

        when(authorService.createAuthor(any())).thenReturn(response);

        mockMvc.perform(post("/api/authors")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.firstName").value("John"))
                .andExpect(jsonPath("$.lastName").value("Doe"));
    }

    @Test
    @WithMockUser
    void createAuthor_ShouldReturn400_WhenValidationFails() throws Exception {
        AuthorRequest request = new AuthorRequest();
        // Missing required fields

        mockMvc.perform(post("/api/authors")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.errors").isNotEmpty())
                .andExpect(jsonPath("$.errors.firstName").value("First name is required"))
                .andExpect(jsonPath("$.errors.lastName").value("Last name is required"))
                .andExpect(jsonPath("$.timestamp").exists());
    }

    @Test
    @WithMockUser
    void getAuthor_ShouldReturnAuthor_WhenExists() throws Exception {
        AuthorResponse response = createAuthorResponse();
        when(authorService.getAuthorById(1L)).thenReturn(response);

        mockMvc.perform(get("/api/authors/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.firstName").value("John"))
                .andExpect(jsonPath("$.lastName").value("Doe"));
    }

    @Test
    @WithMockUser
    void getAuthor_ShouldReturn404_WhenNotExists() throws Exception {
        when(authorService.getAuthorById(999L))
                .thenThrow(new EntityNotFoundException("Author", 999L));

        mockMvc.perform(get("/api/authors/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Author not found with id: 999"))
                .andExpect(jsonPath("$.timestamp").exists())
                .andExpect(jsonPath("$.errors").doesNotExist());
    }

    @Test
    @WithMockUser
    void getAllAuthors_ShouldReturnList() throws Exception {
        List<AuthorResponse> authors = Arrays.asList(
                createAuthorResponse(),
                createAnotherAuthorResponse()
        );
        when(authorService.getAllAuthors()).thenReturn(authors);

        mockMvc.perform(get("/api/authors"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].firstName").value("John"))
                .andExpect(jsonPath("$[0].lastName").value("Doe"))
                .andExpect(jsonPath("$[1].id").value(2))
                .andExpect(jsonPath("$[1].firstName").value("Jane"))
                .andExpect(jsonPath("$[1].lastName").value("Smith"));
    }

    @Test
    @WithMockUser
    void getAllAuthors_ShouldReturnEmptyList() throws Exception {
        when(authorService.getAllAuthors()).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/api/authors"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    @WithMockUser
    void searchAuthors_ShouldReturnFilteredAuthors() throws Exception {
        List<AuthorResponse> authors = Arrays.asList(createAuthorResponse());
        when(authorService.getAuthorsByLastName("Doe")).thenReturn(authors);

        mockMvc.perform(get("/api/authors/search")
                        .param("lastName", "Doe"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].lastName").value("Doe"))
                .andExpect(jsonPath("$[0].firstName").value("John"))
                .andExpect(jsonPath("$[0].id").value(1));
    }

    @Test
    @WithMockUser
    void searchAuthors_ShouldReturnEmptyList_WhenNoMatches() throws Exception {
        when(authorService.getAuthorsByLastName("NonExistent"))
                .thenReturn(Collections.emptyList());

        mockMvc.perform(get("/api/authors/search")
                        .param("lastName", "NonExistent"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    @WithMockUser
    void updateAuthor_ShouldReturnUpdatedAuthor() throws Exception {
        AuthorRequest request = createAuthorRequest();
        request.setLastName("Smith");

        AuthorResponse response = createAuthorResponse();
        response.setLastName("Smith");

        when(authorService.updateAuthor(eq(1L), any(AuthorRequest.class))).thenReturn(response);

        mockMvc.perform(put("/api/authors/1")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.firstName").value("John"))
                .andExpect(jsonPath("$.lastName").value("Smith"));
    }

    @Test
    @WithMockUser
    void updateAuthor_ShouldReturn404_WhenAuthorNotFound() throws Exception {
        AuthorRequest request = createAuthorRequest();

        when(authorService.updateAuthor(eq(999L), any(AuthorRequest.class)))
                .thenThrow(new EntityNotFoundException("Author", 999L));

        mockMvc.perform(put("/api/authors/999")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Author not found with id: 999"))
                .andExpect(jsonPath("$.timestamp").exists())
                .andExpect(jsonPath("$.errors").doesNotExist());
    }

    @Test
    @WithMockUser
    void updateAuthor_ShouldReturn400_WhenValidationFails() throws Exception {
        AuthorRequest request = new AuthorRequest();
        // Missing required fields

        mockMvc.perform(put("/api/authors/1")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.errors").isNotEmpty())
                .andExpect(jsonPath("$.errors.firstName").value("First name is required"))
                .andExpect(jsonPath("$.errors.lastName").value("Last name is required"))
                .andExpect(jsonPath("$.timestamp").exists());
    }

    @Test
    @WithMockUser
    void deleteAuthor_ShouldReturnNoContent() throws Exception {
        mockMvc.perform(delete("/api/authors/1")
                        .with(csrf()))
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));
    }

    private AuthorRequest createAuthorRequest() {
        AuthorRequest request = new AuthorRequest();
        request.setFirstName("John");
        request.setLastName("Doe");
        return request;
    }

    private AuthorResponse createAuthorResponse() {
        AuthorResponse response = new AuthorResponse();
        response.setId(1L);
        response.setFirstName("John");
        response.setLastName("Doe");
        return response;
    }

    private AuthorResponse createAnotherAuthorResponse() {
        AuthorResponse response = new AuthorResponse();
        response.setId(2L);
        response.setFirstName("Jane");
        response.setLastName("Smith");
        return response;
    }
}