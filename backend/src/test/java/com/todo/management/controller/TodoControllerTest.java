package com.todo.management.controller;

import com.todo.management.model.Todo;
import com.todo.management.service.TodoService;
import jakarta.ws.rs.core.Response;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TodoControllerTest {

    @Mock
    private TodoService todoService;

    @InjectMocks
    private TodoController todoController;

    private Todo testTodo;

    @BeforeEach
    void setUp() {
        testTodo = new Todo("1", "Test task", "01.01.2024");
    }

    @Test
    void testGetAllTodosSuccess() {
        List<Todo> expectedTodos = Arrays.asList(testTodo, new Todo("2", "Task 2", "02.02.2024"));
        when(todoService.getAllTodos()).thenReturn(expectedTodos);

        Response response = todoController.getAllTodos();

        assertEquals(Response.Status.OK.getStatusCode(), response.getStatus());
        assertEquals(expectedTodos, response.getEntity());
        verify(todoService).getAllTodos();
    }

    @Test
    void testGetAllTodosException() {
        when(todoService.getAllTodos()).thenThrow(new RuntimeException("Database error"));

        Response response = todoController.getAllTodos();

        assertEquals(Response.Status.INTERNAL_SERVER_ERROR.getStatusCode(), response.getStatus());
        assertTrue(response.getEntity().toString().contains("Failed to retrieve todos"));
        verify(todoService).getAllTodos();
    }

    @Test
    void testCreateTodoSuccess() {
        Todo todoToCreate = new Todo(null, "New task", "01.01.2024");
        when(todoService.createTodo(any(Todo.class))).thenReturn(testTodo);

        Response response = todoController.createTodo(todoToCreate);

        assertEquals(Response.Status.CREATED.getStatusCode(), response.getStatus());
        assertEquals(testTodo, response.getEntity());
        verify(todoService).createTodo(todoToCreate);
    }

    @Test
    void testCreateTodoWithNullTodo() {
        Response response = todoController.createTodo(null);

        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), response.getStatus());
        assertTrue(response.getEntity().toString().contains("Todo cannot be null"));
        verify(todoService, never()).createTodo(any(Todo.class));
    }

    @Test
    void testCreateTodoWithInvalidData() {
        Todo invalidTodo = new Todo(null, "", "01.01.2024");
        when(todoService.createTodo(any(Todo.class)))
                .thenThrow(new IllegalArgumentException("Todo description cannot be null or empty"));

        Response response = todoController.createTodo(invalidTodo);

        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), response.getStatus());
        assertTrue(response.getEntity().toString().contains("Todo description cannot be null or empty"));
        verify(todoService).createTodo(invalidTodo);
    }

    @Test
    void testCreateTodoException() {
        Todo todoToCreate = new Todo(null, "New task", "01.01.2024");
        when(todoService.createTodo(any(Todo.class))).thenThrow(new RuntimeException("Database error"));

        Response response = todoController.createTodo(todoToCreate);

        assertEquals(Response.Status.INTERNAL_SERVER_ERROR.getStatusCode(), response.getStatus());
        assertTrue(response.getEntity().toString().contains("Failed to create todo"));
        verify(todoService).createTodo(todoToCreate);
    }

    @Test
    void testDeleteTodoSuccess() {
        when(todoService.deleteTodo("1")).thenReturn(true);

        Response response = todoController.deleteTodo("1");

        assertEquals(Response.Status.NO_CONTENT.getStatusCode(), response.getStatus());
        verify(todoService).deleteTodo("1");
    }

    @Test
    void testDeleteTodoNotFound() {
        when(todoService.deleteTodo("1")).thenReturn(false);

        Response response = todoController.deleteTodo("1");

        assertEquals(Response.Status.NOT_FOUND.getStatusCode(), response.getStatus());
        assertTrue(response.getEntity().toString().contains("Todo not found"));
        verify(todoService).deleteTodo("1");
    }

    @Test
    void testDeleteTodoWithNullId() {
        Response response = todoController.deleteTodo(null);

        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), response.getStatus());
        assertTrue(response.getEntity().toString().contains("Todo ID cannot be empty"));
        verify(todoService, never()).deleteTodo(any());
    }

    @Test
    void testDeleteTodoWithEmptyId() {
        Response response = todoController.deleteTodo("   ");

        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), response.getStatus());
        assertTrue(response.getEntity().toString().contains("Todo ID cannot be empty"));
        verify(todoService, never()).deleteTodo(any());
    }

    @Test
    void testDeleteTodoWithInvalidId() {
        when(todoService.deleteTodo("invalid-id"))
                .thenThrow(new IllegalArgumentException("Todo ID cannot be null or empty"));

        Response response = todoController.deleteTodo("invalid-id");

        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), response.getStatus());
        assertTrue(response.getEntity().toString().contains("Todo ID cannot be null or empty"));
        verify(todoService).deleteTodo("invalid-id");
    }

    @Test
    void testDeleteTodoException() {
        when(todoService.deleteTodo("1")).thenThrow(new RuntimeException("Database error"));

        Response response = todoController.deleteTodo("1");

        assertEquals(Response.Status.INTERNAL_SERVER_ERROR.getStatusCode(), response.getStatus());
        assertTrue(response.getEntity().toString().contains("Failed to delete todo"));
        verify(todoService).deleteTodo("1");
    }
}