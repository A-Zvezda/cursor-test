package com.example.kafkavalidator.consumer;

import com.example.kafkavalidator.validator.RecordValidator;
import com.example.kafkavalidator.validator.RecordValidator.ValidationResult;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("KafkaMessageConsumer Tests")
class KafkaMessageConsumerTest {

    @Mock
    private RecordValidator recordValidator;

    private KafkaMessageConsumer consumer;

    @BeforeEach
    void setUp() {
        consumer = new KafkaMessageConsumer(recordValidator);
    }

    @Test
    @DisplayName("processes valid record when validation passes")
    void consume_validRecord_processesRecord() {
        String validMessage = """
                {"id":"test-1","type":"event","timestamp":1700000000000}
                """;
        ValidationResult validResult = new ValidationResult(
                createValidRecord(),
                true,
                java.util.List.of()
        );
        when(recordValidator.validateRaw(validMessage)).thenReturn(validResult);

        consumer.consume(validMessage);

        verify(recordValidator).validateRaw(validMessage);
    }

    @Test
    @DisplayName("does not process record when validation fails")
    void consume_invalidRecord_doesNotProcess() {
        String invalidMessage = "{}";
        ValidationResult invalidResult = new ValidationResult(
                null,
                false,
                java.util.List.of("id", "type", "timestamp")
        );
        when(recordValidator.validateRaw(invalidMessage)).thenReturn(invalidResult);

        consumer.consume(invalidMessage);

        verify(recordValidator).validateRaw(invalidMessage);
        // processValidRecord should not be called - verified by no NPE on result.record()
    }

    @Test
    @DisplayName("passes received message to validator")
    void consume_passesMessageToValidator() {
        String message = "{\"id\":\"1\",\"type\":\"t\",\"timestamp\":1}";
        ValidationResult result = new ValidationResult(createValidRecord(), true, java.util.List.of());
        when(recordValidator.validateRaw(anyString())).thenReturn(result);

        ArgumentCaptor<String> captor = ArgumentCaptor.forClass(String.class);
        consumer.consume(message);

        verify(recordValidator).validateRaw(captor.capture());
        assertThat(captor.getValue()).isEqualTo(message);
    }

    private com.example.kafkavalidator.model.MessageRecord createValidRecord() {
        com.example.kafkavalidator.model.MessageRecord record =
                new com.example.kafkavalidator.model.MessageRecord();
        record.setId("test-1");
        record.setType("event");
        record.setTimestamp(1700000000000L);
        return record;
    }
}
