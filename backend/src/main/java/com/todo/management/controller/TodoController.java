package com.todo.management.controller;

import com.todo.management.model.Todo;
import com.todo.management.service.TodoService;
import jakarta.validation.Valid;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@Path("/api/todos")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class TodoController {
    private static final Logger logger = LoggerFactory.getLogger(TodoController.class);

    private final TodoService todoService;

    @Autowired
    public TodoController(TodoService todoService) {
        this.todoService = todoService;
    }

    @GET
    public Response getAllTodos() {
        logger.info("REST: GET /api/todos - Retrieving all todos");
        try {
            List<Todo> todos = todoService.getAllTodos();
            logger.info("REST: Successfully retrieved {} todos", todos.size());
            return Response.ok(todos).build();
        } catch (Exception e) {
            logger.error("REST: Error retrieving todos", e);
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("{\"error\":\"Failed to retrieve todos\"}")
                    .build();
        }
    }

    @POST
    public Response createTodo(@Valid Todo todo) {
        logger.info("REST: POST /api/todos - Creating new todo");
        try {
            if (todo == null) {
                logger.warn("REST: Received null todo in request");
                return Response.status(Response.Status.BAD_REQUEST)
                        .entity("{\"error\":\"Todo cannot be null\"}")
                        .build();
            }

            Todo createdTodo = todoService.createTodo(todo);
            logger.info("REST: Successfully created todo with id: {}", createdTodo.getId());
            return Response.status(Response.Status.CREATED)
                    .entity(createdTodo)
                    .build();
        } catch (IllegalArgumentException e) {
            logger.warn("REST: Invalid todo data: {}", e.getMessage());
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("{\"error\":\"" + e.getMessage() + "\"}")
                    .build();
        } catch (Exception e) {
            logger.error("REST: Error creating todo", e);
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("{\"error\":\"Failed to create todo\"}")
                    .build();
        }
    }

    @DELETE
    @Path("/{id}")
    public Response deleteTodo(@PathParam("id") String id) {
        logger.info("REST: DELETE /api/todos/{} - Deleting todo", id);
        try {
            if (id == null || id.trim().isEmpty()) {
                logger.warn("REST: Received empty or null id for deletion");
                return Response.status(Response.Status.BAD_REQUEST)
                        .entity("{\"error\":\"Todo ID cannot be empty\"}")
                        .build();
            }

            boolean deleted = todoService.deleteTodo(id);
            if (deleted) {
                logger.info("REST: Successfully deleted todo with id: {}", id);
                return Response.status(Response.Status.NO_CONTENT).build();
            } else {
                logger.warn("REST: Todo with id {} not found for deletion", id);
                return Response.status(Response.Status.NOT_FOUND)
                        .entity("{\"error\":\"Todo not found\"}")
                        .build();
            }
        } catch (IllegalArgumentException e) {
            logger.warn("REST: Invalid id for deletion: {}", e.getMessage());
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("{\"error\":\"" + e.getMessage() + "\"}")
                    .build();
        } catch (Exception e) {
            logger.error("REST: Error deleting todo with id: {}", id, e);
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("{\"error\":\"Failed to delete todo\"}")
                    .build();
        }
    }
}