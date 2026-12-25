package com.example.agenda.event.task.repository;

import com.example.agenda.task.model.Task;

import java.util.List;

public interface EventTaskDao {
    boolean addTask(int eventId, int taskId);

    boolean removeTask(int eventId, int taskId);

    List<Task> findTasksByEventId(int eventId);

    boolean exists(int eventId, int taskId);
}
