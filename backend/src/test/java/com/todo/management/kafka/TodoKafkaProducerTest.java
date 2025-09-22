package com.todo.management.kafka;

import com.todo.management.model.Todo;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;

import java.util.concurrent.CompletableFuture;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TodoKafkaProducerTest {

    @Mock
    private KafkaTemplate<String, String> kafkaTemplate;

    @Mock
    private CompletableFuture<SendResult<String, String>> future;

    @InjectMocks
    private TodoKafkaProducer todoKafkaProducer;

    private Todo testTodo;

    @BeforeEach
    void setUp() {
        testTodo = new Todo("1", "Test task", "01.01.2024");
    }

    @Test
    void testPublishTodoCreatedEvent() {
        when(kafkaTemplate.send(eq("todo-events"), eq("1"), anyString())).thenReturn(future);

        todoKafkaProducer.publishTodoCreatedEvent(testTodo);

        verify(kafkaTemplate).send(eq("todo-events"), eq("1"), anyString());
        verify(future).whenComplete(any());
    }

    @Test
    void testPublishTodoDeletedEvent() {
        when(kafkaTemplate.send(eq("todo-events"), eq("1"), anyString())).thenReturn(future);

        todoKafkaProducer.publishTodoDeletedEvent("1");

        verify(kafkaTemplate).send(eq("todo-events"), eq("1"), anyString());
        verify(future).whenComplete(any());
    }
}