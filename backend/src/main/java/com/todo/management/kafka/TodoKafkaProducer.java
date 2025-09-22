package com.todo.management.kafka;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.todo.management.model.Todo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

@Service
public class TodoKafkaProducer {
    private static final Logger logger = LoggerFactory.getLogger(TodoKafkaProducer.class);

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    @Autowired
    public TodoKafkaProducer(KafkaTemplate<String, String> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
        this.objectMapper = new ObjectMapper();
    }

    public void publishTodoCreatedEvent(Todo todo) {
        try {
            Map<String, Object> event = new HashMap<>();
            event.put("id", todo.getId());
            event.put("description", todo.getDescription());
            event.put("completionDate", todo.getCompletionDate());
            event.put("eventType", "TODO_CREATED");
            event.put("timestamp", System.currentTimeMillis());

            String message = objectMapper.writeValueAsString(event);

            CompletableFuture<SendResult<String, String>> future =
                kafkaTemplate.send("todo-events", todo.getId(), message);

            future.whenComplete((result, ex) -> {
                if (ex == null) {
                    logger.info("Published todo created event for id: {} with offset: {}",
                        todo.getId(), result.getRecordMetadata().offset());
                } else {
                    logger.error("Failed to publish todo created event for id: {}", todo.getId(), ex);
                }
            });

        } catch (Exception e) {
            logger.error("Error publishing todo created event for id: {}", todo.getId(), e);
        }
    }

    public void publishTodoDeletedEvent(String todoId) {
        try {
            Map<String, Object> event = new HashMap<>();
            event.put("id", todoId);
            event.put("eventType", "TODO_DELETED");
            event.put("timestamp", System.currentTimeMillis());

            String message = objectMapper.writeValueAsString(event);

            CompletableFuture<SendResult<String, String>> future =
                kafkaTemplate.send("todo-events", todoId, message);

            future.whenComplete((result, ex) -> {
                if (ex == null) {
                    logger.info("Published todo deleted event for id: {} with offset: {}",
                        todoId, result.getRecordMetadata().offset());
                } else {
                    logger.error("Failed to publish todo deleted event for id: {}", todoId, ex);
                }
            });

        } catch (Exception e) {
            logger.error("Error publishing todo deleted event for id: {}", todoId, e);
        }
    }
}