package com.example.agenda.task.service;

import com.example.agenda.common.utils.Status;
import com.example.agenda.task.repository.TaskDao;
import com.example.agenda.task.dto.TaskCreate;
import com.example.agenda.task.dto.TaskResponse;
import com.example.agenda.task.dto.TaskUpdate;
import com.example.agenda.task.mapper.TaskMapper;
import com.example.agenda.task.model.Task;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

public class TaskService {

    private final TaskDao taskDao;
    private final TaskMapper mapper = TaskMapper.INSTANCE;

    public TaskService(TaskDao taskDao) {
        this.taskDao = Objects.requireNonNull(taskDao);
    }

    public TaskResponse create(TaskCreate dto) {
        validateTitle(dto.title());
        Objects.requireNonNull(dto.dueDate(), "Due date must be an Optional");

        Task task = mapper.toEntity(dto);
        return mapper.toResponse(taskDao.save(task));
    }

    public Optional<TaskResponse> findById(int id) {
        return taskDao.findById(id).map(mapper::toResponse);
    }

    public List<TaskResponse> findAll() {
        return taskDao.findAll().stream()
                .map(mapper::toResponse)
                .toList();
    }

    public List<TaskResponse> findByTitle(String title) {
        return taskDao.findAll().stream()
                .filter(task -> task.getTitle().equalsIgnoreCase(title))
                .map(mapper::toResponse)
                .toList();
    }

    public List<TaskResponse> findByStatus(Status status) {
        return taskDao.findAll().stream()
                .filter(task -> task.getStatus() == status)
                .map(mapper::toResponse)
                .toList();
    }

    public Optional<TaskResponse> update(int id, TaskUpdate dto) {
        validateTitle(dto.title());
        Objects.requireNonNull(dto.dueDate(), "Due date must be an Optional");

        return taskDao.findById(id)
                .map(existing -> mapper.toUpdatedEntity(existing, dto))
                .map(taskDao::update)
                .map(mapper::toResponse);
    }

    public Optional<TaskResponse> markCompleted(int id) {
        return taskDao.findById(id)
                .map(task -> {
                    task.setStatus(Status.COMPLETED);
                    return mapper.toResponse(taskDao.update(task));
                });
    }

    public boolean delete(int id) {
        Optional<Task> task = taskDao.findById(id);
        task.ifPresent(taskDao::delete);
        return task.isPresent();
    }

    private void validateTitle(String title) {
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Task title cannot be blank");
        }
        if (title.length() > 45) {
            throw new IllegalArgumentException("Task title cannot exceed 45 characters");
        }
    }
}
