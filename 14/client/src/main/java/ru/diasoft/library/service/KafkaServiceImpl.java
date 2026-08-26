package ru.diasoft.library.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;
import ru.diasoft.library.dto.general.AuthorDto;
import ru.diasoft.library.kafka.KafkaProducer;

@Service
public class KafkaServiceImpl implements KafkaService {

    private final ObjectMapper objectMapper;
    private final KafkaProducer kafkaProducer;

    public KafkaServiceImpl(ObjectMapper objectMapper, KafkaProducer kafkaProducer) {
        this.objectMapper = objectMapper;
        this.kafkaProducer = kafkaProducer;
    }

    @Override
    public void createAuthor(AuthorDto authorDto) {
        try {
            String jsonMessage = objectMapper.writeValueAsString(authorDto);
            kafkaProducer.sendMessage(jsonMessage, "author-created");
        } catch (JsonProcessingException jsonProcessingException) {
            throw new RuntimeException("Error serializing AuthorDto", jsonProcessingException);
        }
    }
}
