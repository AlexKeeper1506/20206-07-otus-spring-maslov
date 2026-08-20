package ru.diasoft.library.service;

import ru.diasoft.library.dto.request.GenreRequest;
import ru.diasoft.library.dto.response.GenreResponse;

import java.util.List;

public interface GenreService {

    GenreResponse createGenre(GenreRequest request);

    GenreResponse getGenreById(Long id);

    List<GenreResponse> getAllGenres();

    GenreResponse updateGenre(Long id, GenreRequest request);

    void deleteGenre(Long id);
}