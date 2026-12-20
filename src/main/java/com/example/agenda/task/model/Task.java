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
    private LocalDate createdOn;
    private Status status;

    public Task(String title, String description, Priority priority, LocalDate dueDate) {
        this.title = title;
        this.description = description;
        this.priority = priority;
        this.dueDate = dueDate;
        this.createdOn = LocalDate.now();
        this.status = Status.NOT_COMPLETED;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setPriority(Priority priority) {
        this.priority = priority;
    }

    public void setDueDate(LocalDate dueDate) {
        this.dueDate = dueDate;
    }

    public String getTitle() {
        return title;
    }

    public void setStatus(Status status) {
        this.status = status;
    }

    public Status getStatus() {
        return status;
    }

    @Override
    public String toString() {
        return "TASK: " + this.title + " |Priority: " + this.priority + " |Due date´: " + this.dueDate + " |Created on: " + this.createdOn;
    }
}
