package ru.diasoft.library.service;

import ru.diasoft.library.dto.general.AuthorDto;
import ru.diasoft.library.dto.response.AuthorResponse;

import java.util.List;

public interface ViewerService {

    List<AuthorResponse> getAllAuthors();

    AuthorDto createAuthor(AuthorDto authorDto);
}
