package com.example.kafkavalidator.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * Model representing a Kafka message record.
 * Required fields: id, type, timestamp
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class MessageRecord {

    private String id;
    private String type;
    private Long timestamp;
    private String payload;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public Long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(Long timestamp) {
        this.timestamp = timestamp;
    }

    public String getPayload() {
        return payload;
    }

    public void setPayload(String payload) {
        this.payload = payload;
    }
}
