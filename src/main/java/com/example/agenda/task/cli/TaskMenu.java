package com.example.agenda.task.cli;

import com.example.agenda.common.utils.Priority;
import com.example.agenda.common.utils.ScannerUtility;
import com.example.agenda.task.model.Task;
import com.example.agenda.task.service.TaskService;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Scanner;

public class TaskMenu {

    private final TaskService taskService = TaskService.getInstance();

    public void Start() {
        int option = 1;
        while (option != 0) {
            option = ScannerUtility.readInt("MANAGE YOUR TASKS\n" +
                    "1. View your tasks\n" +
                    "2. Search tasks by name\n" +
                    "3. Create a new task\n" +
                    "4. Mark as completed\n" +
                    "5. Update a task\n" +
                    "6. Delete tasks\n" +
                    "0. Go Back");
            switch (option) {
                case 1:
                    System.out.println(taskService.getTasks());
                    break;
                case 2:
                    System.out.println(taskService.getTasksByName());
                    break;
                case 3:
                    taskService.addTask();
                    break;
                case 4:
                    taskService.markCompleted();
                    break;
                case 5:
                    taskService.updateTask();
                    break;
                case 6:
                    taskService.deleteTask();
                    break;
                case 0:
                    option = 0;
                    break;
            }
        }
    }


}
