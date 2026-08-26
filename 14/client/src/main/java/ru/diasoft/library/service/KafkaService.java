package ru.diasoft.library.service;

import ru.diasoft.library.dto.general.AuthorDto;

public interface KafkaService {

    void createAuthor(AuthorDto authorDto);
}
