package com.example.kafkavalidator.model;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("MessageRecord Tests")
class MessageRecordTest {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    @DisplayName("deserializes JSON to MessageRecord")
    void deserialization_createsValidRecord() throws Exception {
        String json = """
                {"id":"msg-123","type":"event","timestamp":1700000000000,"payload":"data"}
                """;

        MessageRecord record = objectMapper.readValue(json, MessageRecord.class);

        assertThat(record.getId()).isEqualTo("msg-123");
        assertThat(record.getType()).isEqualTo("event");
        assertThat(record.getTimestamp()).isEqualTo(1700000000000L);
        assertThat(record.getPayload()).isEqualTo("data");
    }

    @Test
    @DisplayName("handles JSON with extra fields (ignoreUnknown)")
    void deserialization_ignoresUnknownFields() throws Exception {
        String json = """
                {"id":"1","type":"t","timestamp":1,"unknownField":"ignored"}
                """;

        MessageRecord record = objectMapper.readValue(json, MessageRecord.class);

        assertThat(record.getId()).isEqualTo("1");
        assertThat(record.getType()).isEqualTo("t");
        assertThat(record.getTimestamp()).isEqualTo(1L);
    }

    @Test
    @DisplayName("getters and setters work correctly")
    void gettersSetters_workCorrectly() {
        MessageRecord record = new MessageRecord();
        record.setId("id-1");
        record.setType("type-1");
        record.setTimestamp(123L);
        record.setPayload("payload-1");

        assertThat(record.getId()).isEqualTo("id-1");
        assertThat(record.getType()).isEqualTo("type-1");
        assertThat(record.getTimestamp()).isEqualTo(123L);
        assertThat(record.getPayload()).isEqualTo("payload-1");
    }
}
