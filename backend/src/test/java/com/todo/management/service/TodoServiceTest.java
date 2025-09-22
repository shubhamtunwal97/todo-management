package com.todo.management.service;

import com.todo.management.kafka.TodoKafkaProducer;
import com.todo.management.model.Todo;
import com.todo.management.repository.TodoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TodoServiceTest {

    @Mock
    private TodoRepository todoRepository;

    @Mock
    private TodoKafkaProducer kafkaProducer;

    @InjectMocks
    private TodoService todoService;

    private Todo testTodo;

    @BeforeEach
    void setUp() {
        testTodo = new Todo("1", "Test task", "01.01.2024");
    }

    @Test
    void testGetAllTodos() {
        List<Todo> expectedTodos = Arrays.asList(testTodo, new Todo("2", "Task 2", "02.02.2024"));
        when(todoRepository.findAll()).thenReturn(expectedTodos);

        List<Todo> actualTodos = todoService.getAllTodos();

        assertEquals(expectedTodos, actualTodos);
        verify(todoRepository).findAll();
    }

    @Test
    void testCreateTodo() {
        Todo todoToCreate = new Todo(null, "New task", "01.01.2024");
        when(todoRepository.save(any(Todo.class))).thenReturn(testTodo);

        Todo createdTodo = todoService.createTodo(todoToCreate);

        assertEquals(testTodo, createdTodo);
        verify(todoRepository).save(todoToCreate);
        verify(kafkaProducer).publishTodoCreatedEvent(testTodo);
    }

    @Test
    void testCreateTodoWithNullDescription() {
        Todo todoWithNullDescription = new Todo(null, null, "01.01.2024");

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> todoService.createTodo(todoWithNullDescription));

        assertEquals("Todo description cannot be null or empty", exception.getMessage());
        verify(todoRepository, never()).save(any(Todo.class));
        verify(kafkaProducer, never()).publishTodoCreatedEvent(any(Todo.class));
    }

    @Test
    void testCreateTodoWithEmptyDescription() {
        Todo todoWithEmptyDescription = new Todo(null, "   ", "01.01.2024");

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> todoService.createTodo(todoWithEmptyDescription));

        assertEquals("Todo description cannot be null or empty", exception.getMessage());
        verify(todoRepository, never()).save(any(Todo.class));
        verify(kafkaProducer, never()).publishTodoCreatedEvent(any(Todo.class));
    }

    @Test
    void testDeleteTodoSuccess() {
        when(todoRepository.deleteById("1")).thenReturn(true);

        boolean result = todoService.deleteTodo("1");

        assertTrue(result);
        verify(todoRepository).deleteById("1");
        verify(kafkaProducer).publishTodoDeletedEvent("1");
    }

    @Test
    void testDeleteTodoNotFound() {
        when(todoRepository.deleteById("1")).thenReturn(false);

        boolean result = todoService.deleteTodo("1");

        assertFalse(result);
        verify(todoRepository).deleteById("1");
        verify(kafkaProducer, never()).publishTodoDeletedEvent(anyString());
    }

    @Test
    void testDeleteTodoWithNullId() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> todoService.deleteTodo(null));

        assertEquals("Todo ID cannot be null or empty", exception.getMessage());
        verify(todoRepository, never()).deleteById(anyString());
        verify(kafkaProducer, never()).publishTodoDeletedEvent(anyString());
    }

    @Test
    void testDeleteTodoWithEmptyId() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> todoService.deleteTodo("   "));

        assertEquals("Todo ID cannot be null or empty", exception.getMessage());
        verify(todoRepository, never()).deleteById(anyString());
        verify(kafkaProducer, never()).publishTodoDeletedEvent(anyString());
    }

    @Test
    void testGetTodoById() {
        when(todoRepository.findById("1")).thenReturn(Optional.of(testTodo));

        Optional<Todo> result = todoService.getTodoById("1");

        assertTrue(result.isPresent());
        assertEquals(testTodo, result.get());
        verify(todoRepository).findById("1");
    }

    @Test
    void testGetTodoByIdNotFound() {
        when(todoRepository.findById("1")).thenReturn(Optional.empty());

        Optional<Todo> result = todoService.getTodoById("1");

        assertFalse(result.isPresent());
        verify(todoRepository).findById("1");
    }

    @Test
    void testTodoExists() {
        when(todoRepository.existsById("1")).thenReturn(true);

        boolean exists = todoService.todoExists("1");

        assertTrue(exists);
        verify(todoRepository).existsById("1");
    }

    @Test
    void testGetTodoCount() {
        when(todoRepository.count()).thenReturn(5L);

        long count = todoService.getTodoCount();

        assertEquals(5L, count);
        verify(todoRepository).count();
    }
}