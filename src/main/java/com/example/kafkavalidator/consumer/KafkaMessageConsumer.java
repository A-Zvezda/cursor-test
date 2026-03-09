package com.example.kafkavalidator.consumer;

import com.example.kafkavalidator.model.MessageRecord;
import com.example.kafkavalidator.validator.RecordValidator;
import com.example.kafkavalidator.validator.RecordValidator.ValidationResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class KafkaMessageConsumer {

    private static final Logger log = LoggerFactory.getLogger(KafkaMessageConsumer.class);

    private final RecordValidator recordValidator;

    public KafkaMessageConsumer(RecordValidator recordValidator) {
        this.recordValidator = recordValidator;
    }

    @KafkaListener(topics = "${kafka.topic.name:validation-topic}", groupId = "${kafka.consumer.group-id:validation-group}")
    public void consume(String message) {
        log.debug("Received Kafka message: {}", message);

        ValidationResult result = recordValidator.validateRaw(message);

        if (result.valid()) {
            processValidRecord(result.record());
        }
    }

    private void processValidRecord(MessageRecord record) {
        log.info("Processing valid record: id={}, type={}, timestamp={}",
                record.getId(), record.getType(), record.getTimestamp());
        // Add business logic here for valid records
    }
}
