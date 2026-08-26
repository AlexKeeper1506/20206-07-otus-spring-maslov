package ru.diasoft.library.kafka;

import org.apache.kafka.clients.producer.ProducerRecord;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;

@Service
public class KafkaProducer {

    private static final String TOPIC = "events1";

    private final KafkaTemplate<String, String> kafkaTemplate;

    public KafkaProducer(KafkaTemplate<String, String> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void sendMessage(String message, String eventType) {
        ProducerRecord<String, String> record = new ProducerRecord<>(TOPIC, message);
        record.headers()
                .add("event-type", eventType.getBytes(StandardCharsets.UTF_8))
                .add("source", "client-app".getBytes(StandardCharsets.UTF_8))
                .add("timestamp", String.valueOf(System.currentTimeMillis()).getBytes(StandardCharsets.UTF_8));

        kafkaTemplate.send(record);
    }
}
