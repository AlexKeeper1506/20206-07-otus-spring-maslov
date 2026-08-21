package ru.diasoft.library.controller;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import ru.diasoft.library.dto.request.AuthorRequest;
import ru.diasoft.library.dto.response.AuthorResponse;
import ru.diasoft.library.service.AuthorService;

import java.util.List;

@RestController
@RequestMapping("/api/authors")
public class AuthorController {

    private final AuthorService authorService;

    public AuthorController(AuthorService authorService) {
        this.authorService = authorService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAuthority('AUTHOR_WRITE')")
    public AuthorResponse createAuthor(@Valid @RequestBody AuthorRequest request) {
        return authorService.createAuthor(request);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('AUTHOR_READ')")
    public AuthorResponse getAuthor(@PathVariable Long id) {
        return authorService.getAuthorById(id);
    }

    @GetMapping
    @PreAuthorize("hasAuthority('AUTHOR_READ')")
    public List<AuthorResponse> getAllAuthors() {
        return authorService.getAllAuthors();
    }

    @GetMapping("/search")
    @PreAuthorize("hasAuthority('AUTHOR_READ')")
    public List<AuthorResponse> searchAuthors(@NotNull @NotEmpty @RequestParam String lastName) {
        return authorService.getAuthorsByLastName(lastName);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('AUTHOR_WRITE')")
    public AuthorResponse updateAuthor(
            @PathVariable Long id,
            @Valid @RequestBody AuthorRequest request
    ) {
        return authorService.updateAuthor(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasAuthority('AUTHOR_DELETE')")
    public void deleteAuthor(@PathVariable Long id) {
        authorService.deleteAuthor(id);
    }
}