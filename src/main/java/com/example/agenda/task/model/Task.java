package com.example.agenda.task.model;

import com.example.agenda.common.utils.Priority;
import com.example.agenda.common.utils.Status;

import java.sql.Date;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class Task {
    private String title;
    private String description;
    private Priority priority;
    private LocalDate dueDate;
    private LocalDateTime createdOn;
    private Status status;

    public Task(String title, String description, Priority priority, LocalDate dueDate) {
        this.title = title;
        this.description = description;
        this.priority = Priority.MEDIUM;
        this.dueDate = dueDate;
        this.createdOn = LocalDateTime.now();
        this.status = Status.NOT_COMPLETED;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public Priority getPriority() {
        return priority;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public LocalDateTime getCreatedOn() {
        return createdOn;
    }

    public Status getStatus() {
        return status;
    }

    @Override
    public String toString() {
        return "TASK: " + this.title + " |Priority: " + this.priority + " |Due date´: " + this.dueDate + " |Created on: " + this.createdOn;
    }
}
