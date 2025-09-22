package com.todo.management.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TodoTest {

    @Test
    void testTodoCreation() {
        Todo todo = new Todo("1", "Test task", "01.01.2024");

        assertEquals("1", todo.getId());
        assertEquals("Test task", todo.getDescription());
        assertEquals("01.01.2024", todo.getCompletionDate());
    }

    @Test
    void testTodoDefaultConstructor() {
        Todo todo = new Todo();

        assertNull(todo.getId());
        assertNull(todo.getDescription());
        assertNull(todo.getCompletionDate());
    }

    @Test
    void testTodoEquality() {
        Todo todo1 = new Todo("1", "Test task", "01.01.2024");
        Todo todo2 = new Todo("1", "Different task", "02.02.2024");
        Todo todo3 = new Todo("2", "Test task", "01.01.2024");

        assertEquals(todo1, todo2);
        assertNotEquals(todo1, todo3);
        assertNotEquals(todo1, null);
        assertNotEquals(todo1, "string");
    }

    @Test
    void testTodoHashCode() {
        Todo todo1 = new Todo("1", "Test task", "01.01.2024");
        Todo todo2 = new Todo("1", "Different task", "02.02.2024");

        assertEquals(todo1.hashCode(), todo2.hashCode());
    }

    @Test
    void testTodoToString() {
        Todo todo = new Todo("1", "Test task", "01.01.2024");
        String expected = "Todo{id='1', description='Test task', completionDate='01.01.2024'}";

        assertEquals(expected, todo.toString());
    }

    @Test
    void testSetters() {
        Todo todo = new Todo();

        todo.setId("test-id");
        todo.setDescription("Test description");
        todo.setCompletionDate("15.12.2023");

        assertEquals("test-id", todo.getId());
        assertEquals("Test description", todo.getDescription());
        assertEquals("15.12.2023", todo.getCompletionDate());
    }
}