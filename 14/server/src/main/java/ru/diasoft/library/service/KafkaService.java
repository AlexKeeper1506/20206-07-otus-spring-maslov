package ru.diasoft.library.service;

import ru.diasoft.library.dto.response.AuthorResponse;

public interface KafkaService {

    AuthorResponse createAuthor(String message);
}
