# Kafka Validation Application

A Spring Boot application that consumes messages from Kafka, validates records for required fields, and reports validation failures via Micrometer metrics and application logs.

## Requirements

- Java 17+
- Maven 3.6+
- Kafka (for runtime)

## Required Message Fields

Each Kafka message must contain the following fields (JSON):

- **id** – non-empty string
- **type** – non-empty string  
- **timestamp** – numeric value (epoch milliseconds)

## Project Structure

```
src/main/java/com/example/kafkavalidator/
├── KafkaValidationApplication.java    # Application entry point
├── consumer/KafkaMessageConsumer.java # Kafka listener
├── model/MessageRecord.java           # Message model
└── validator/RecordValidator.java     # Validation + Micrometer metrics
```

## Configuration

Edit `src/main/resources/application.properties`:

| Property | Description | Default |
|----------|-------------|---------|
| spring.kafka.bootstrap-servers | Kafka broker addresses | localhost:9092 |
| kafka.topic.name | Topic to consume from | validation-topic |
| kafka.consumer.group-id | Consumer group ID | validation-group |

## Metrics

Validation failures are exposed via Micrometer:

- **kafka.validation.errors** – counter incremented when a message has missing required fields
  - Tag: `type=missing_field`

Metrics are available at `/actuator/metrics/kafka.validation.errors` when Actuator is enabled.

## Building

```bash
mvn clean package
```

## Running

```bash
mvn spring-boot:run
```

Ensure Kafka is running and the topic `validation-topic` exists.

## Tests

```bash
mvn test
```

## Example Valid Message

```json
{
  "id": "msg-1",
  "type": "event",
  "timestamp": 1700000000000,
  "payload": "optional data"
}
```

## Example Invalid Message (triggers metric + log)

```json
{
  "id": "msg-1",
  "type": "event"
}
```

Missing `timestamp` – the application will increment `kafka.validation.errors`, log an error, and skip processing.
