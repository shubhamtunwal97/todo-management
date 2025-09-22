package com.todo.management.repository;

import com.todo.management.model.Todo;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class TodoRepositoryTest {

    private TodoRepository todoRepository;

    @BeforeEach
    void setUp() {
        todoRepository = new TodoRepository();
    }

    @Test
    void testSaveNewTodo() {
        Todo todo = new Todo(null, "Test task", "01.01.2024");

        Todo savedTodo = todoRepository.save(todo);

        assertNotNull(savedTodo.getId());
        assertEquals("Test task", savedTodo.getDescription());
        assertEquals("01.01.2024", savedTodo.getCompletionDate());
    }

    @Test
    void testSaveExistingTodo() {
        Todo todo = new Todo("existing-id", "Test task", "01.01.2024");

        Todo savedTodo = todoRepository.save(todo);

        assertEquals("existing-id", savedTodo.getId());
        assertEquals("Test task", savedTodo.getDescription());
    }

    @Test
    void testFindAll() {
        Todo todo1 = new Todo(null, "Task 1", "01.01.2024");
        Todo todo2 = new Todo(null, "Task 2", "02.02.2024");

        todoRepository.save(todo1);
        todoRepository.save(todo2);

        List<Todo> todos = todoRepository.findAll();

        assertEquals(2, todos.size());
    }

    @Test
    void testFindById() {
        Todo todo = new Todo(null, "Test task", "01.01.2024");
        Todo savedTodo = todoRepository.save(todo);

        Optional<Todo> foundTodo = todoRepository.findById(savedTodo.getId());

        assertTrue(foundTodo.isPresent());
        assertEquals(savedTodo.getId(), foundTodo.get().getId());
    }

    @Test
    void testFindByIdNotFound() {
        Optional<Todo> foundTodo = todoRepository.findById("non-existing-id");

        assertFalse(foundTodo.isPresent());
    }

    @Test
    void testDeleteById() {
        Todo todo = new Todo(null, "Test task", "01.01.2024");
        Todo savedTodo = todoRepository.save(todo);

        boolean deleted = todoRepository.deleteById(savedTodo.getId());

        assertTrue(deleted);
        assertFalse(todoRepository.existsById(savedTodo.getId()));
    }

    @Test
    void testDeleteByIdNotFound() {
        boolean deleted = todoRepository.deleteById("non-existing-id");

        assertFalse(deleted);
    }

    @Test
    void testExistsById() {
        Todo todo = new Todo(null, "Test task", "01.01.2024");
        Todo savedTodo = todoRepository.save(todo);

        assertTrue(todoRepository.existsById(savedTodo.getId()));
        assertFalse(todoRepository.existsById("non-existing-id"));
    }

    @Test
    void testCount() {
        assertEquals(0, todoRepository.count());

        todoRepository.save(new Todo(null, "Task 1", "01.01.2024"));
        assertEquals(1, todoRepository.count());

        todoRepository.save(new Todo(null, "Task 2", "02.02.2024"));
        assertEquals(2, todoRepository.count());
    }

    @Test
    void testClear() {
        todoRepository.save(new Todo(null, "Task 1", "01.01.2024"));
        todoRepository.save(new Todo(null, "Task 2", "02.02.2024"));

        assertEquals(2, todoRepository.count());

        todoRepository.clear();

        assertEquals(0, todoRepository.count());
        assertTrue(todoRepository.findAll().isEmpty());
    }

    @Test
    void testIdGeneration() {
        Todo todo1 = todoRepository.save(new Todo(null, "Task 1", "01.01.2024"));
        Todo todo2 = todoRepository.save(new Todo(null, "Task 2", "02.02.2024"));

        assertEquals("1", todo1.getId());
        assertEquals("2", todo2.getId());
    }
}