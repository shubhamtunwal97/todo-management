package com.todo.management.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

import java.util.Objects;

public class Todo {
    private String id;

    @NotBlank(message = "Description is required")
    private String description;

    @Pattern(regexp = "^\\d{2}\\.\\d{2}\\.\\d{4}$", message = "Completion date must be in DD.MM.YYYY format")
    private String completionDate;

    public Todo() {}

    public Todo(String id, String description, String completionDate) {
        this.id = id;
        this.description = description;
        this.completionDate = completionDate;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getCompletionDate() {
        return completionDate;
    }

    public void setCompletionDate(String completionDate) {
        this.completionDate = completionDate;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Todo todo = (Todo) o;
        return Objects.equals(id, todo.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Todo{" +
                "id='" + id + '\'' +
                ", description='" + description + '\'' +
                ", completionDate='" + completionDate + '\'' +
                '}';
    }
}