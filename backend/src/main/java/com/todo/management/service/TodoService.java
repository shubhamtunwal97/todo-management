package com.todo.management.service;

import com.todo.management.kafka.TodoKafkaProducer;
import com.todo.management.model.Todo;
import com.todo.management.repository.TodoRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class TodoService {
    private static final Logger logger = LoggerFactory.getLogger(TodoService.class);

    private final TodoRepository todoRepository;
    private final TodoKafkaProducer kafkaProducer;

    @Autowired
    public TodoService(TodoRepository todoRepository, TodoKafkaProducer kafkaProducer) {
        this.todoRepository = todoRepository;
        this.kafkaProducer = kafkaProducer;
    }

    public List<Todo> getAllTodos() {
        logger.debug("Service: Retrieving all todos");
        List<Todo> todos = todoRepository.findAll();
        logger.info("Service: Found {} todos", todos.size());
        return todos;
    }

    public Todo createTodo(Todo todo) {
        logger.debug("Service: Creating new todo with description: {}", todo.getDescription());

        if (todo.getDescription() == null || todo.getDescription().trim().isEmpty()) {
            throw new IllegalArgumentException("Todo description cannot be null or empty");
        }

        Todo savedTodo = todoRepository.save(todo);
        logger.info("Service: Successfully created todo with id: {}", savedTodo.getId());

        kafkaProducer.publishTodoCreatedEvent(savedTodo);

        return savedTodo;
    }

    public boolean deleteTodo(String id) {
        logger.debug("Service: Attempting to delete todo with id: {}", id);

        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("Todo ID cannot be null or empty");
        }

        boolean deleted = todoRepository.deleteById(id);
        if (deleted) {
            logger.info("Service: Successfully deleted todo with id: {}", id);
            kafkaProducer.publishTodoDeletedEvent(id);
        } else {
            logger.warn("Service: Todo with id {} not found for deletion", id);
        }
        return deleted;
    }

    public Optional<Todo> getTodoById(String id) {
        logger.debug("Service: Finding todo by id: {}", id);
        return todoRepository.findById(id);
    }

    public boolean todoExists(String id) {
        return todoRepository.existsById(id);
    }

    public long getTodoCount() {
        return todoRepository.count();
    }
}