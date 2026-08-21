package ru.diasoft.library.controller;

import org.springframework.web.bind.annotation.*;
import ru.diasoft.library.dto.general.AuthorDto;
import ru.diasoft.library.dto.response.AuthorResponse;
import ru.diasoft.library.service.ViewerService;

import java.util.List;

@RestController
@RequestMapping("/api/authors")
public class ViewerController {

    private final ViewerService viewerService;

    public ViewerController(ViewerService viewerService) {
        this.viewerService = viewerService;
    }

    @GetMapping
    public List<AuthorResponse> getAllAuthors() {
        return viewerService.getAllAuthors();
    }

    @PostMapping
    public AuthorDto createAuthor(@RequestBody AuthorDto authorDto) {
        return viewerService.createAuthor(authorDto);
    }
}
