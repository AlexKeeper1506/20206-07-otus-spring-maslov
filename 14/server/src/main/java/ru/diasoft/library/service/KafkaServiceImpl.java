package ru.diasoft.library.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import ru.diasoft.library.dto.request.AuthorRequest;
import ru.diasoft.library.dto.response.AuthorResponse;

@Service
public class KafkaServiceImpl implements KafkaService {

    private static final Logger logger = LoggerFactory.getLogger(KafkaServiceImpl.class);

    private final ObjectMapper objectMapper;
    private final AuthorService authorService;

    public KafkaServiceImpl(ObjectMapper objectMapper, AuthorService authorService) {
        this.objectMapper = objectMapper;
        this.authorService = authorService;
    }

    @Override
    public AuthorResponse createAuthor(String message) {
        try {
            AuthorRequest authorRequest = objectMapper.readValue(message, AuthorRequest.class);
            logger.info("Received author: {} {}", authorRequest.getFirstName(), authorRequest.getLastName());
            return authorService.createAuthor(authorRequest);
        } catch (JsonProcessingException jsonProcessingException) {
            throw new RuntimeException("Error deserializing AuthorDto", jsonProcessingException);
        }
    }
}
