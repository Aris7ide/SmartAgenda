package com.example.agenda.application.menu;

import com.example.agenda.common.exception.DatabaseException;
import com.example.agenda.common.exception.EntityNotFound;
import com.example.agenda.common.utils.ScannerUtility;
import com.example.agenda.event.cli.EventTaskMenu;
import com.example.agenda.event.task.service.EventTaskService;
import com.example.agenda.task.dto.TaskResponse;
import com.example.agenda.task.service.TaskService;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class EventTaskMenuImpl implements EventTaskMenu {
    private final EventTaskService eventTaskService;
    private final TaskService taskService;

    public EventTaskMenuImpl(EventTaskService eventTaskService, TaskService taskService) {
        this.eventTaskService = eventTaskService;
        this.taskService = taskService;
    }

    @Override
    public void runMainMenu() {
        while (true) {
            int option = ScannerUtility.readInt("""
                    MANAGE EVENT TASKS
                    1. View tasks for an event
                    2. Add a task to an event
                    3. Remove a task from an event
                    0. Go Back""");
            try {
                switch (option) {
                    case 1 -> showTasks(eventTaskService.getTasksForEvent(ScannerUtility.readInt("Event ID?")));
                    case 2 -> runAddEventMenu();
                    case 3 -> runRemoveEventMenu();
                    case 0 -> { return; }
                    default -> System.out.println("Invalid option");
                }
            } catch (EntityNotFound | DatabaseException e) {
                System.err.println(e.getMessage());
            }
        }
    }

    @Override
    public void runAddEventMenu() {
        int eventId = ScannerUtility.readInt("Event ID?");
        int taskId = selectTask(findAvailableTasks(eventId), "No tasks available to add");
        if (taskId == 0) return;
        eventTaskService.addTaskToEvent(eventId, taskId);
        System.out.println("Task added to event successfully");
    }

    @Override
    public void runRemoveEventMenu() {
        int eventId = ScannerUtility.readInt("Event ID?");
        int taskId = selectTask(eventTaskService.getTasksForEvent(eventId), "No tasks linked to this event");
        if (taskId == 0) return;
        eventTaskService.removeTaskFromEvent(eventId, taskId);
        System.out.println("Task removed from event successfully");
    }

    private List<TaskResponse> findAvailableTasks(int eventId) {
        Set<Integer> linkedIds = eventTaskService.getTasksForEvent(eventId).stream()
                .map(TaskResponse::id)
                .collect(Collectors.toSet());
        return taskService.findAll().stream()
                .filter(task -> !linkedIds.contains(task.id()))
                .toList();
    }

    private int selectTask(List<TaskResponse> tasks, String emptyMessage) {
        if (tasks.isEmpty()) {
            System.out.println(emptyMessage);
            return 0;
        }
        showTasks(tasks);
        while (true) {
            int id = ScannerUtility.readInt("Task ID? (0 to cancel)");
            if (id == 0 || tasks.stream().anyMatch(task -> task.id() == id)) return id;
            System.out.println("Choose a task from the list");
        }
    }

    private void showTasks(List<TaskResponse> tasks) {
        if (tasks.isEmpty()) {
            System.out.println("No tasks linked to this event");
            return;
        }
        for (TaskResponse task : tasks) {
            System.out.printf("[%d] %s | %s | %s%n", task.id(), task.title(), task.priority(), task.status());
        }
    }
}
