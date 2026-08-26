package ru.diasoft.library.kafka;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Service;
import ru.diasoft.library.dto.response.AuthorResponse;
import ru.diasoft.library.service.KafkaService;

@Service
public class KafkaConsumer {

    private static final String EXPECTED_SOURCE = "client-app";
    private static final String EXPECTED_EVENT_TYPE = "author-created";

    private static final Logger logger = LoggerFactory.getLogger(KafkaConsumer.class);

    private final KafkaService kafkaService;

    public KafkaConsumer(KafkaService kafkaService) {
        this.kafkaService = kafkaService;
    }

    @KafkaListener(topics = "events1", groupId = "server-group")
    public void listen(
            String message,
            @Header(value = "event-type", required = false) String eventType,
            @Header(value = "source", required = false) String source
    ) {
        if (!EXPECTED_SOURCE.equals(source)) {
            logger.warn("Received message with unknown source: {}. Message: {}", source, message);
            return;
        }

        if (!EXPECTED_EVENT_TYPE.equals(eventType)) {
            logger.warn("Received message with unknown event type: {}. Message: {}", eventType, message);
            return;
        }

        try {
            AuthorResponse createdAuthor = kafkaService.createAuthor(message);
            logger.info("Author was successfully created: {}", createdAuthor);
        } catch (Exception exception) {
            logger.error("Exception during creating an author. Message: {}, Exception: {}", message, exception.getMessage(), exception);
        }
    }
}
