package com.example.agenda.task.cli;

import com.example.agenda.common.exception.DatabaseException;
import com.example.agenda.common.utils.Priority;
import com.example.agenda.common.utils.ScannerUtility;
import com.example.agenda.common.utils.Status;
import com.example.agenda.task.dto.TaskCreate;
import com.example.agenda.task.dto.TaskResponse;
import com.example.agenda.task.dto.TaskUpdate;
import com.example.agenda.task.service.TaskService;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public class TaskMenu {

    private final TaskService taskService;

    public TaskMenu(TaskService taskService) {
        this.taskService = taskService;
    }

    public void Start() {
        while (true) {
            int option = ScannerUtility.readInt("""
                    MANAGE YOUR TASKS
                    1. View your tasks
                    2. Search tasks by name
                    3. Create a new task
                    4. Mark as completed
                    5. Update a task
                    6. Delete tasks
                    0. Go Back""");

            switch (option) {
                case 1 -> viewTasks();
                case 2 -> showTasks(taskService.findByTitle(ScannerUtility.readString("What's the title?")));
                case 3 -> createTask();
                case 4 -> markCompleted();
                case 5 -> updateTask();
                case 6 -> deleteTask();
                case 0 -> { return; }
                default -> System.out.println("Invalid option");
            }
        }
    }

    private void viewTasks() {
        int option = ScannerUtility.readInt("""
                What tasks do you want to see?
                1. All tasks
                2. All tasks to complete
                3. All tasks completed
                0. Go Back""");

        switch (option) {
            case 1 -> showTasks(taskService.findAll());
            case 2 -> showTasks(taskService.findByStatus(Status.NOT_COMPLETED));
            case 3 -> showTasks(taskService.findByStatus(Status.COMPLETED));
            case 0 -> { }
            default -> System.out.println("Invalid option");
        }
    }

    private void createTask() {
        String title = ScannerUtility.readString("CREATE TASK\nWhat's the title?");
        String description = ScannerUtility.readString("What's the description?");
        Priority priority = Priority.MEDIUM;
        if (ScannerUtility.readYorN("Priority? Y/N").equalsIgnoreCase("Y")) {
            priority = ScannerUtility.readPriority("What's the priority?\nLOW/MEDIUM/HIGH");
        }

        Optional<LocalDateTime> dueDate = readDueDate();
        TaskResponse created = taskService.create(new TaskCreate(title, description, priority, dueDate));
        System.out.println("Task created successfully (ID: " + created.id() + ")");
    }

    private void markCompleted() {
        int id = ScannerUtility.readInt("Task ID to complete?");
        if (taskService.markCompleted(id).isPresent()) {
            System.out.println("Task completed successfully");
        } else {
            System.out.println("No such task found");
        }
    }

    private void updateTask() {
        int id = ScannerUtility.readInt("Task ID to update?");
        Optional<TaskResponse> selected = taskService.findById(id);
        if (selected.isEmpty()) {
            System.out.println("No such task found");
            return;
        }

        TaskResponse existing = selected.get();
        showTasks(List.of(existing));
        String title = existing.title();
        String description = existing.description();
        Priority priority = existing.priority();
        Optional<LocalDateTime> dueDate = existing.dueDate();
        Status status = existing.status();

        while (true) {
            int option = ScannerUtility.readInt("""
                    What do you want to update?
                    1. Title
                    2. Description
                    3. Priority
                    4. Due date
                    0. Save changes""");

            switch (option) {
                case 1 -> title = ScannerUtility.readString("New title:");
                case 2 -> description = ScannerUtility.readString("New description:");
                case 3 -> priority = ScannerUtility.readPriority("New priority:");
                case 4 -> dueDate = readDueDate();
                case 0 -> {
                    TaskUpdate update = new TaskUpdate(title, description, priority, dueDate);
                    if (taskService.update(id, update).isPresent()) {
                        System.out.println("Task updated successfully");
                    } else {
                        System.out.println("No such task found");
                    }
                    return;
                }
                default -> System.out.println("Invalid option");
            }
        }
    }

    private void deleteTask() {
        int id = ScannerUtility.readInt("Task ID to delete?");
        Optional<TaskResponse> selected = taskService.findById(id);
        if (selected.isEmpty()) {
            System.out.println("No such task found");
            return;
        }

        showTasks(List.of(selected.get()));
        if (ScannerUtility.readYorN("Delete this task? Y/N").equalsIgnoreCase("Y")) {
            if (taskService.delete(id)) {
                System.out.println("Task removed successfully");
            } else {
                System.out.println("No such task found");
            }
        }
    }

    private Optional<LocalDateTime> readDueDate() {
        if (ScannerUtility.readYorN("Does it have a due date? Y/N").equalsIgnoreCase("Y")) {
            return Optional.of(ScannerUtility.readDate().atStartOfDay());
        }
        return Optional.empty();
    }

    private void showTasks(List<TaskResponse> tasks) {
        if (tasks.isEmpty()) {
            System.out.println("No tasks found");
            return;
        }

        for (TaskResponse task : tasks) {
            System.out.printf("[%d] %s | %s | %s | Due: %s%n",
                    task.id(), task.title(), task.priority(), task.status(),
                    task.dueDate().map(LocalDateTime::toString).orElse("None"));
            System.out.println(task.description());
        }
    }
}
