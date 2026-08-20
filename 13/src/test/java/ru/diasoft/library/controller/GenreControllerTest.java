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
import ru.diasoft.library.dto.request.GenreRequest;
import ru.diasoft.library.dto.response.GenreResponse;
import ru.diasoft.library.exception.EntityNotFoundException;
import ru.diasoft.library.service.GenreService;
import ru.diasoft.library.service.JwtServiceImpl;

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

@WebMvcTest(GenreController.class)
@Import(value = {TestSecurityConfig.class, JwtServiceImpl.class})
@AutoConfigureMockMvc(addFilters = false)
class GenreControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private GenreService genreService;

    @Test
    @WithMockUser(authorities = "GENRE_READ")
    void getGenres_ShouldReturn200_WhenAuthenticated() throws Exception {
        mockMvc.perform(get("/api/genres"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(authorities = "GENRE_READ")
    void getGenreById_ShouldReturn200_WhenAuthenticated() throws Exception {
        mockMvc.perform(get("/api/genres/1"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(authorities = "GENRE_WRITE")
    void createGenre_ShouldReturnCreatedGenre() throws Exception {
        GenreRequest request = createGenreRequest();
        GenreResponse response = createGenreResponse();

        when(genreService.createGenre(any(GenreRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/genres")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Science Fiction"));
    }

    @Test
    @WithMockUser(authorities = "GENRE_WRITE")
    void createGenre_ShouldReturn400_WhenValidationFails() throws Exception {
        GenreRequest request = new GenreRequest();
        // Missing required field

        mockMvc.perform(post("/api/genres")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.errors").isNotEmpty())
                .andExpect(jsonPath("$.errors.name").value("Name is required"))
                .andExpect(jsonPath("$.timestamp").exists());
    }

    @Test
    @WithMockUser(authorities = "GENRE_READ")
    void getGenre_ShouldReturnGenre_WhenExists() throws Exception {
        GenreResponse response = createGenreResponse();
        when(genreService.getGenreById(1L)).thenReturn(response);

        mockMvc.perform(get("/api/genres/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Science Fiction"));
    }

    @Test
    @WithMockUser(authorities = "GENRE_READ")
    void getGenre_ShouldReturn404_WhenNotExists() throws Exception {
        when(genreService.getGenreById(999L))
                .thenThrow(new EntityNotFoundException("Genre", 999L));

        mockMvc.perform(get("/api/genres/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Genre not found with id: 999"))
                .andExpect(jsonPath("$.timestamp").exists())
                .andExpect(jsonPath("$.errors").doesNotExist());
    }

    @Test
    @WithMockUser(authorities = "GENRE_READ")
    void getAllGenres_ShouldReturnList() throws Exception {
        List<GenreResponse> genres = Arrays.asList(
                createGenreResponse(),
                createAnotherGenreResponse()
        );
        when(genreService.getAllGenres()).thenReturn(genres);

        mockMvc.perform(get("/api/genres"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].name").value("Science Fiction"))
                .andExpect(jsonPath("$[1].id").value(2))
                .andExpect(jsonPath("$[1].name").value("Fantasy"));
    }

    @Test
    @WithMockUser(authorities = "GENRE_READ")
    void getAllGenres_ShouldReturnEmptyList() throws Exception {
        when(genreService.getAllGenres()).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/api/genres"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    @WithMockUser(authorities = "GENRE_WRITE")
    void updateGenre_ShouldReturnUpdatedGenre() throws Exception {
        GenreRequest request = createGenreRequest();
        request.setName("Updated Genre");

        GenreResponse response = createGenreResponse();
        response.setName("Updated Genre");

        when(genreService.updateGenre(eq(1L), any(GenreRequest.class))).thenReturn(response);

        mockMvc.perform(put("/api/genres/1")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Updated Genre"));
    }

    @Test
    @WithMockUser(authorities = "GENRE_WRITE")
    void updateGenre_ShouldReturn404_WhenGenreNotFound() throws Exception {
        GenreRequest request = createGenreRequest();

        when(genreService.updateGenre(eq(999L), any(GenreRequest.class)))
                .thenThrow(new EntityNotFoundException("Genre", 999L));

        mockMvc.perform(put("/api/genres/999")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Genre not found with id: 999"))
                .andExpect(jsonPath("$.timestamp").exists())
                .andExpect(jsonPath("$.errors").doesNotExist());
    }

    @Test
    @WithMockUser(authorities = "GENRE_WRITE")
    void updateGenre_ShouldReturn400_WhenValidationFails() throws Exception {
        GenreRequest request = new GenreRequest();
        // Missing required field

        mockMvc.perform(put("/api/genres/1")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.errors").isNotEmpty())
                .andExpect(jsonPath("$.errors.name").value("Name is required"))
                .andExpect(jsonPath("$.timestamp").exists());
    }

    @Test
    @WithMockUser(authorities = "GENRE_DELETE")
    void deleteGenre_ShouldReturnNoContent() throws Exception {
        mockMvc.perform(delete("/api/genres/1")
                        .with(csrf()))
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));
    }

    private GenreRequest createGenreRequest() {
        GenreRequest request = new GenreRequest();
        request.setName("Science Fiction");
        return request;
    }

    private GenreResponse createGenreResponse() {
        GenreResponse response = new GenreResponse();
        response.setId(1L);
        response.setName("Science Fiction");
        return response;
    }

    private GenreResponse createAnotherGenreResponse() {
        GenreResponse response = new GenreResponse();
        response.setId(2L);
        response.setName("Fantasy");
        return response;
    }
}