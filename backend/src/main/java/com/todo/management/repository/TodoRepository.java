package com.todo.management.repository;

import com.todo.management.model.Todo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Repository;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class TodoRepository {
    private static final Logger logger = LoggerFactory.getLogger(TodoRepository.class);

    private final Map<String, Todo> todos = new ConcurrentHashMap<>();
    private final AtomicLong idGenerator = new AtomicLong(1);

    public List<Todo> findAll() {
        logger.debug("Retrieving all todos. Current count: {}", todos.size());
        return new ArrayList<>(todos.values());
    }

    public Optional<Todo> findById(String id) {
        logger.debug("Finding todo by id: {}", id);
        return Optional.ofNullable(todos.get(id));
    }

    public Todo save(Todo todo) {
        if (todo.getId() == null || todo.getId().isEmpty()) {
            todo.setId(String.valueOf(idGenerator.getAndIncrement()));
        }
        todos.put(todo.getId(), todo);
        logger.info("Saved todo with id: {}", todo.getId());
        return todo;
    }

    public boolean deleteById(String id) {
        logger.debug("Attempting to delete todo with id: {}", id);
        Todo removed = todos.remove(id);
        if (removed != null) {
            logger.info("Successfully deleted todo with id: {}", id);
            return true;
        }
        logger.warn("Todo with id {} not found for deletion", id);
        return false;
    }

    public boolean existsById(String id) {
        return todos.containsKey(id);
    }

    public long count() {
        return todos.size();
    }

    public void clear() {
        logger.info("Clearing all todos");
        todos.clear();
        idGenerator.set(1);
    }
}