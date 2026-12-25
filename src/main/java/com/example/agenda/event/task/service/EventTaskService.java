package com.example.agenda.event.task.service;

import com.example.agenda.task.dto.TaskResponse;

import java.util.List;

public interface EventTaskService {
    void addTaskToEvent(int eventId, int taskId);

    void removeTaskFromEvent(int eventId, int taskId);

    List<TaskResponse> getTasksForEvent(int eventId);
}
