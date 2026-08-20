package ru.diasoft.library.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.diasoft.library.domain.Genre;
import ru.diasoft.library.exception.EntityNotFoundException;
import ru.diasoft.library.repository.GenreRepository;
import ru.diasoft.library.dto.request.GenreRequest;
import ru.diasoft.library.dto.response.GenreResponse;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class GenreServiceImpl implements GenreService {

    private final GenreRepository genreRepository;

    public GenreServiceImpl(GenreRepository genreRepository) {
        this.genreRepository = genreRepository;
    }

    @Transactional
    public GenreResponse createGenre(GenreRequest request) {
        Genre genre = new Genre(request.getName());
        Genre savedGenre = genreRepository.save(genre);
        return GenreResponse.fromEntity(savedGenre);
    }

    @Transactional(readOnly = true)
    public GenreResponse getGenreById(Long id) {
        return genreRepository.findById(id)
                .map(GenreResponse::fromEntity)
                .orElseThrow(() -> new EntityNotFoundException("Genre", id));
    }

    @Transactional(readOnly = true)
    public List<GenreResponse> getAllGenres() {
        return genreRepository.findAll().stream()
                .map(GenreResponse::fromEntity)
                .collect(Collectors.toList());
    }

    @Transactional
    public GenreResponse updateGenre(Long id, GenreRequest request) {
        Genre genre = genreRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Genre", id));

        if (request.getName() != null) {
            genre.setName(request.getName());
        }

        Genre savedGenre = genreRepository.save(genre);
        return GenreResponse.fromEntity(savedGenre);
    }

    @Transactional
    public void deleteGenre(Long id) {
        genreRepository.deleteById(id);
    }
}