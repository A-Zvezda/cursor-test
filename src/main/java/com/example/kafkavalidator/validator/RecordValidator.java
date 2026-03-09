package com.example.kafkavalidator.validator;

import com.example.kafkavalidator.config.ValidationProperties;
import com.example.kafkavalidator.model.MessageRecord;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * Validates Kafka message records for required fields.
 * Records validation failures via Micrometer and logs errors.
 */
@Component
public class RecordValidator {

    private static final Logger log = LoggerFactory.getLogger(RecordValidator.class);

    private final ObjectMapper objectMapper;
    private final Counter validationErrorCounter;
    private final List<String> requiredFields;

    public RecordValidator(ObjectMapper objectMapper,
                           MeterRegistry meterRegistry,
                           ValidationProperties validationProperties) {
        this.objectMapper = objectMapper;
        this.validationErrorCounter = Counter.builder("kafka.validation.errors")
                .description("Number of Kafka messages with missing required fields")
                .tag("type", "missing_field")
                .register(meterRegistry);
        this.requiredFields = List.copyOf(validationProperties.getRequiredFields());
    }

    /**
     * Validates the given message record for required fields.
     *
     * @param record the record to validate
     * @return true if valid, false if any required field is missing
     */
    public boolean validate(MessageRecord record) {
        List<String> missingFields = findMissingFields(record);

        if (missingFields.isEmpty()) {
            return true;
        }

        validationErrorCounter.increment();
        log.error("Validation failed: required fields not found - missing fields: {}, record: {}",
                missingFields, record);

        return false;
    }

    /**
     * Parses raw JSON and validates the record.
     *
     * @param rawMessage the raw JSON message from Kafka
     * @return ValidationResult containing the parsed record and validation status
     */
    public ValidationResult validateRaw(String rawMessage) {
        MessageRecord record;
        try {
            record = objectMapper.readValue(rawMessage, MessageRecord.class);
        } catch (JsonProcessingException e) {
            validationErrorCounter.increment();
            log.error("Validation failed: unable to parse message as JSON - {}", e.getMessage());
            return new ValidationResult(null, false, List.of("parse_error"));
        }

        List<String> missingFields = findMissingFields(record);
        if (!missingFields.isEmpty()) {
            validationErrorCounter.increment();
            log.error("Validation failed: required fields not found - missing fields: {}, record: {}",
                    missingFields, record);
            return new ValidationResult(record, false, missingFields);
        }

        return new ValidationResult(record, true, List.of());
    }

    private List<String> findMissingFields(MessageRecord record) {
        List<String> missing = new ArrayList<>();

        if (record == null) {
            return new ArrayList<>(requiredFields);
        }

        if (requiredFields.contains("id") && (record.getId() == null || record.getId().isBlank())) {
            missing.add("id");
        }
        if (requiredFields.contains("type") && (record.getType() == null || record.getType().isBlank())) {
            missing.add("type");
        }
        if (requiredFields.contains("timestamp") && record.getTimestamp() == null) {
            missing.add("timestamp");
        }

        return missing;
    }

    public record ValidationResult(MessageRecord record, boolean valid, List<String> missingFields) {}
}
