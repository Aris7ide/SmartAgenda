package com.example.agenda.event.task.service;

import com.example.agenda.common.exception.EntityNotFound;
import com.example.agenda.event.mapper.EventMapper;
import com.example.agenda.event.repository.EventRepository;
import com.example.agenda.event.task.repository.EventTaskDao;
import com.example.agenda.task.dto.TaskResponse;
import com.example.agenda.task.mapper.TaskMapper;
import com.example.agenda.task.repository.TaskDao;
import org.mapstruct.factory.Mappers;

import java.util.List;

public class EventTaskServiceImpl implements EventTaskService {
    private final EventTaskDao eventTaskDao;
    private final EventRepository eventRepository;
    private final TaskDao taskDao;
    private final TaskMapper mapper;

    public EventTaskServiceImpl(EventTaskDao eventTaskDao, EventRepository eventRepository, TaskDao taskDao) {
        this.eventTaskDao = eventTaskDao;
        this.eventRepository = eventRepository;
        this.taskDao = taskDao;
        this.mapper = Mappers.getMapper(TaskMapper.class);
    }

    @Override
    public void addTaskToEvent(int eventId, int taskId) {
        validateInputs(eventId, taskId);
        eventTaskDao.addTask(eventId, taskId);
    }

    @Override
    public void removeTaskFromEvent(int eventId, int taskId) {
        validateInputs(eventId, taskId);
        eventTaskDao.removeTask(eventId, taskId);
    }

    @Override
    public List<TaskResponse> getTasksForEvent(int eventId) {
        validateEvent(eventId);
        return eventTaskDao
                .findTasksByEventId(eventId)
                .stream()
                .map(mapper::toResponse)
                .toList();
    }

    private void validateInputs(int eventId, int taskId) {
        validateTask(taskId);
        validateEvent(eventId);
    }

    private void validateTask(int taskId) {
        if (taskDao.findById(taskId).isEmpty()) {
            throw new EntityNotFound("Task with id " + taskId + " not found");
        }
    }

    private void validateEvent(int eventId) {
        if (eventRepository.findById(eventId).isEmpty()) {
            throw new EntityNotFound("Event with id " + eventId + " not found");
        }
    }

}
