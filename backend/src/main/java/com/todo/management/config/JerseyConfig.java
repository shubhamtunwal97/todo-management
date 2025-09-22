package com.todo.management.config;

import com.todo.management.controller.TodoController;
import org.glassfish.jersey.server.ResourceConfig;
import org.springframework.stereotype.Component;

@Component
public class JerseyConfig extends ResourceConfig {

    public JerseyConfig() {
        register(TodoController.class);
        register(CorsFilter.class);
    }
}