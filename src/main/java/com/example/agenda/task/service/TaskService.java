package com.example.agenda.task.service;

import com.example.agenda.common.utils.Priority;
import com.example.agenda.common.utils.ScannerUtility;
import com.example.agenda.common.utils.Status;
import com.example.agenda.task.model.Task;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class TaskService {

    //PATTERN SINGLETON, SOLO SE CREA UNA VEZ
    private static TaskService instance;
    private List<Task> tasks;

    private String title;
    private String description;
    private Priority priority;
    private LocalDate dueDate;

    private TaskService() {
        this.tasks = new ArrayList<>();
    }

    public static TaskService getInstance() {
        if (instance == null) {
            instance = new TaskService();
        }
        return instance;
    }

    public void addTask() {
            title = ScannerUtility.readString("CREATE TASK \nWhat's the title?");
            description = ScannerUtility.readString("What's the description?");


            String priorityYN = ScannerUtility.readYorN("Priority? Y/N");
            if (priorityYN.equals("Y")) {
                priority = ScannerUtility.readPriority("What's the priority? \n LOW/MEDIUM/HIGH");
            } if  (priorityYN.equals("N")) {
                priority = Priority.MEDIUM;
            }

            String dueDateYN = ScannerUtility.readString("Does it have a due date? Y/N");
            if (dueDateYN.equalsIgnoreCase("Y")) {
                dueDate = ScannerUtility.readDate();
            }

            Task task = new Task(title, description, priority, dueDate);
            tasks.add(task);
            System.out.println("TASK CREATED CORRECTLY");
    }

    public List<Task> getTasks() {
        int option = 1;

        while (option != 0) {
            option = ScannerUtility.readInt("What tasks do you wanna see?\n" +
                    "1. All tasks\n" +
                    "2. All tasks to complete\n" +
                    "3. All tasks completed");
            switch (option) {
                case 1:
                    option = 0;
                    return tasks.stream().toList();
                case 2:
                    option = 0;
                    return tasks.stream().filter(task -> task.getStatus().equals(Status.NOT_COMPLETED)).toList();
                case 3:
                    option = 0;
                    return tasks.stream().filter(task -> task.getStatus().equals(Status.COMPLETED)).toList();
                default:
                    option = 0;
            }
        }
        return null;
    }

    public List<Task> getTasksByName () {
        String name = ScannerUtility.readString("What's the title?");
        return tasks.stream().filter(task -> task.getTitle().equalsIgnoreCase(name)).toList();
    }

    public void markCompleted() {
        String name = ScannerUtility.readString("What's the title?");
        tasks.stream().filter(task -> task.getTitle().equalsIgnoreCase(name))
                .findFirst().ifPresent(task -> task.setStatus(Status.COMPLETED));
        System.out.println("Task completed successfully");
    }

    public void updateTask() {
        String name  = ScannerUtility.readString("What's the title?");
        Optional<Task> task = tasks.stream().filter(t -> t.getTitle().equalsIgnoreCase(name)).findFirst();
        if (task.isPresent()) {
            int option = 1;
            while (option != 0) {
                option = ScannerUtility.readInt("What do you wanna update?\n" +
                        "1. Title\n" +
                        "2. Description\n" +
                        "3. Priority\n" +
                        "4. Due date\n" +
                        "0. Nothing else");
                switch (option) {
                    case 1:
                        String title = ScannerUtility.readString("New title:");
                        task.get().setTitle(title);
                        System.out.println("Title updated successfully");
                        break;
                    case 2:
                        String description = ScannerUtility.readString("New description:");
                        task.get().setDescription(description);
                        System.out.println("Description updated successfully");
                        break;
                    case 3:
                        Priority priority = ScannerUtility.readPriority("New priority:");
                        task.get().setPriority(priority);
                        System.out.println("Priority updated successfully");
                        break;
                    case 4:
                        LocalDate localDate = ScannerUtility.readDate();
                        task.get().setDueDate(localDate);
                        System.out.println("Due date updated successfully");
                        break;
                    case 0:
                        System.out.println("Done");
                        option = 0;
                        break;
                }
            }
        } else {
            System.out.println("No such task found");
        }
    }

    public void deleteTask() {
        String name = ScannerUtility.readString("What's the title?");
        Optional<Task> task = tasks.stream().filter(t ->  t.getTitle().equalsIgnoreCase(name)).findFirst();
        if (task.isPresent()) {
            tasks.remove(task.get());
            System.out.println("Task removed successfully");
        } else {
            System.out.println("No such task found");
        }
    }
}
