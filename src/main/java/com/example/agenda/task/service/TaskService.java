package com.example.agenda.task.service;

import com.example.agenda.task.model.Task;

import java.util.ArrayList;
import java.util.List;

public class TaskService {

    //PATTERN SINGLETON, SOLO SE CREA UNA VEZ
    private static TaskService instance;
    private List<Task> tasks;

    private TaskService() {
        this.tasks = new ArrayList<>();
    }

    public static TaskService getInstance() {
        if (instance == null) {
            instance = new TaskService();
        }
        return instance;
    }

    public void addTask(Task task) {
        this.tasks.add(task);
    }

    public List<Task> getTasks() {
        return tasks;
    }
}
