package ru.diasoft.library.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import ru.diasoft.library.dto.request.GenreRequest;
import ru.diasoft.library.dto.response.GenreResponse;
import ru.diasoft.library.service.GenreService;

import java.util.List;

@RestController
@RequestMapping("/api/genres")
public class GenreController {

    private final GenreService genreService;

    public GenreController(GenreService genreService) {
        this.genreService = genreService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAuthority('GENRE_WRITE')")
    public GenreResponse createGenre(@Valid @RequestBody GenreRequest request) {
        return genreService.createGenre(request);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('GENRE_READ')")
    public GenreResponse getGenre(@PathVariable Long id) {
        return genreService.getGenreById(id);
    }

    @GetMapping
    @PreAuthorize("hasAuthority('GENRE_READ')")
    public List<GenreResponse> getAllGenres() {
        return genreService.getAllGenres();
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('GENRE_WRITE')")
    public GenreResponse updateGenre(
            @PathVariable Long id,
            @Valid @RequestBody GenreRequest request
    ) {
        return genreService.updateGenre(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasAuthority('GENRE_DELETE')")
    public void deleteGenre(@PathVariable Long id) {
        genreService.deleteGenre(id);
    }
}