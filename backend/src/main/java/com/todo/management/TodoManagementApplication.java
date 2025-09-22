package com.todo.management;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;

@SpringBootApplication
public class TodoManagementApplication {
    private static final Logger logger = LoggerFactory.getLogger(TodoManagementApplication.class);

    public static void main(String[] args) {
        logger.info("Starting TODO Management Application");
        ConfigurableApplicationContext context = SpringApplication.run(TodoManagementApplication.class, args);
        logger.info("TODO Management Application started successfully");
        logger.info("Application is available at: http://localhost:8080");
        logger.info("API endpoints available at: http://localhost:8080/api/todos");
    }
}