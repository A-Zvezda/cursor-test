package com.example.kafkavalidator.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.List;

@ConfigurationProperties(prefix = "validation")
public class ValidationProperties {

    /**
     * List of required fields for incoming messages.
     * Defaults to id, type, timestamp.
     */
    private List<String> requiredFields = List.of("id", "type", "timestamp");

    public List<String> getRequiredFields() {
        return requiredFields;
    }

    public void setRequiredFields(List<String> requiredFields) {
        this.requiredFields = requiredFields;
    }
}

