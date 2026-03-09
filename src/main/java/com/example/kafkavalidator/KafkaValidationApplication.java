package com.example.kafkavalidator;

import com.example.kafkavalidator.config.ValidationProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties(ValidationProperties.class)
public class KafkaValidationApplication {

    public static void main(String[] args) {
        SpringApplication.run(KafkaValidationApplication.class, args);
    }
}
