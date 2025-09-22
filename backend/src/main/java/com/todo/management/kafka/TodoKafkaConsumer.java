package com.todo.management.kafka;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.todo.management.model.Todo;
import com.todo.management.service.TodoService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
public class TodoKafkaConsumer {
    private static final Logger logger = LoggerFactory.getLogger(TodoKafkaConsumer.class);

    private final TodoService todoService;
    private final ObjectMapper objectMapper;

    @Autowired
    public TodoKafkaConsumer(TodoService todoService) {
        this.todoService = todoService;
        this.objectMapper = new ObjectMapper();
    }

    @KafkaListener(topics = "todo-creation", groupId = "todo-management-group")
    public void consumeTodoCreationEvent(String message) {
        logger.info("Received Kafka message for todo creation: {}", message);

        try {
            JsonNode jsonNode = objectMapper.readTree(message);

            String description = jsonNode.get("description").asText();
            String completionDate = jsonNode.has("completionDate") ?
                jsonNode.get("completionDate").asText() : null;

            Todo todo = new Todo();
            todo.setDescription(description);
            todo.setCompletionDate(completionDate);

            Todo createdTodo = todoService.createTodo(todo);
            logger.info("Successfully created todo from Kafka event with id: {}", createdTodo.getId());

        } catch (Exception e) {
            logger.error("Failed to process Kafka message for todo creation: {}", message, e);
        }
    }

    @KafkaListener(topics = "todo-deletion", groupId = "todo-management-group")
    public void consumeTodoDeletionEvent(String message) {
        logger.info("Received Kafka message for todo deletion: {}", message);

        try {
            JsonNode jsonNode = objectMapper.readTree(message);
            String todoId = jsonNode.get("id").asText();

            boolean deleted = todoService.deleteTodo(todoId);
            if (deleted) {
                logger.info("Successfully deleted todo from Kafka event with id: {}", todoId);
            } else {
                logger.warn("Todo with id {} not found for deletion via Kafka", todoId);
            }

        } catch (Exception e) {
            logger.error("Failed to process Kafka message for todo deletion: {}", message, e);
        }
    }
}