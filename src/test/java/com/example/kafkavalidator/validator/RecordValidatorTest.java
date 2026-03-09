package com.example.kafkavalidator.validator;

import com.example.kafkavalidator.config.ValidationProperties;
import com.example.kafkavalidator.model.MessageRecord;
import com.example.kafkavalidator.validator.RecordValidator.ValidationResult;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("RecordValidator Tests")
class RecordValidatorTest {

    private RecordValidator recordValidator;
    private MeterRegistry meterRegistry;

    @BeforeEach
    void setUp() {
        meterRegistry = new SimpleMeterRegistry();
        recordValidator = new RecordValidator(new ObjectMapper(), meterRegistry, defaultValidationProperties());
    }

    @Nested
    @DisplayName("validate(MessageRecord)")
    class ValidateRecordTests {

        @Test
        @DisplayName("returns true when all required fields are present")
        void validRecord_returnsTrue() {
            MessageRecord record = createValidRecord();

            boolean result = recordValidator.validate(record);

            assertThat(result).isTrue();
            assertThat(getValidationErrorCount()).isZero();
        }

        @Test
        @DisplayName("returns false and increments metric when id is missing")
        void missingId_returnsFalseAndIncrementsMetric() {
            MessageRecord record = createValidRecord();
            record.setId(null);

            boolean result = recordValidator.validate(record);

            assertThat(result).isFalse();
            assertThat(getValidationErrorCount()).isEqualTo(1);
        }

        @Test
        @DisplayName("returns false when id is blank")
        void blankId_returnsFalse() {
            MessageRecord record = createValidRecord();
            record.setId("   ");

            boolean result = recordValidator.validate(record);

            assertThat(result).isFalse();
            assertThat(getValidationErrorCount()).isEqualTo(1);
        }

        @Test
        @DisplayName("returns false and increments metric when type is missing")
        void missingType_returnsFalseAndIncrementsMetric() {
            MessageRecord record = createValidRecord();
            record.setType(null);

            boolean result = recordValidator.validate(record);

            assertThat(result).isFalse();
            assertThat(getValidationErrorCount()).isEqualTo(1);
        }

        @Test
        @DisplayName("returns false and increments metric when timestamp is missing")
        void missingTimestamp_returnsFalseAndIncrementsMetric() {
            MessageRecord record = createValidRecord();
            record.setTimestamp(null);

            boolean result = recordValidator.validate(record);

            assertThat(result).isFalse();
            assertThat(getValidationErrorCount()).isEqualTo(1);
        }

        @Test
        @DisplayName("returns false when multiple fields are missing")
        void multipleMissingFields_returnsFalseAndIncrementsMetric() {
            MessageRecord record = new MessageRecord();
            record.setPayload("some payload");

            boolean result = recordValidator.validate(record);

            assertThat(result).isFalse();
            assertThat(getValidationErrorCount()).isEqualTo(1);
        }

        @Test
        @DisplayName("returns false when record is null")
        void nullRecord_returnsFalse() {
            boolean result = recordValidator.validate(null);

            assertThat(result).isFalse();
            assertThat(getValidationErrorCount()).isEqualTo(1);
        }
    }

    @Nested
    @DisplayName("validateRaw(String)")
    class ValidateRawTests {

        @Test
        @DisplayName("returns valid result for valid JSON")
        void validJson_returnsValidResult() {
            String json = """
                    {"id":"123","type":"event","timestamp":1234567890}
                    """;

            ValidationResult result = recordValidator.validateRaw(json);

            assertThat(result.valid()).isTrue();
            assertThat(result.record()).isNotNull();
            assertThat(result.record().getId()).isEqualTo("123");
            assertThat(result.record().getType()).isEqualTo("event");
            assertThat(result.record().getTimestamp()).isEqualTo(1234567890L);
            assertThat(result.missingFields()).isEmpty();
            assertThat(getValidationErrorCount()).isZero();
        }

        @Test
        @DisplayName("returns invalid result when required field is missing in JSON")
        void invalidJsonMissingField_returnsInvalidResultAndIncrementsMetric() {
            String json = """
                    {"id":"123","type":"event"}
                    """;

            ValidationResult result = recordValidator.validateRaw(json);

            assertThat(result.valid()).isFalse();
            assertThat(result.missingFields()).containsExactly("timestamp");
            assertThat(getValidationErrorCount()).isEqualTo(1);
        }

        @Test
        @DisplayName("returns invalid result for malformed JSON")
        void malformedJson_returnsInvalidResultAndIncrementsMetric() {
            String json = "not valid json {";

            ValidationResult result = recordValidator.validateRaw(json);

            assertThat(result.valid()).isFalse();
            assertThat(result.record()).isNull();
            assertThat(result.missingFields()).containsExactly("parse_error");
            assertThat(getValidationErrorCount()).isEqualTo(1);
        }

        @Test
        @DisplayName("returns invalid result for empty JSON object")
        void emptyJsonObject_returnsInvalidResult() {
            String json = "{}";

            ValidationResult result = recordValidator.validateRaw(json);

            assertThat(result.valid()).isFalse();
            assertThat(result.missingFields()).containsExactlyInAnyOrder("id", "type", "timestamp");
            assertThat(getValidationErrorCount()).isEqualTo(1);
        }
    }

    private ValidationProperties defaultValidationProperties() {
        ValidationProperties properties = new ValidationProperties();
        properties.setRequiredFields(List.of("id", "type", "timestamp"));
        return properties;
    }

    private MessageRecord createValidRecord() {
        MessageRecord record = new MessageRecord();
        record.setId("msg-1");
        record.setType("event");
        record.setTimestamp(1700000000000L);
        record.setPayload("optional payload");
        return record;
    }

    private double getValidationErrorCount() {
        Counter counter = meterRegistry.find("kafka.validation.errors").counter();
        return counter != null ? counter.count() : 0;
    }
}
