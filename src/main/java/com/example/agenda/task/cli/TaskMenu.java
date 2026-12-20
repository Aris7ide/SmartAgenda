package com.example.agenda.task.cli;

import com.example.agenda.common.utils.Priority;
import com.example.agenda.common.utils.ScannerUtility;
import com.example.agenda.task.model.Task;
import com.example.agenda.task.service.TaskService;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Scanner;

public class TaskMenu {

    Scanner scanner = new Scanner(System.in);
    private String title;
    private String description;
    private Priority priority;
    private LocalDate dueDate;

    public void Start() {
        int option = 1;
        while (option != 0) {
            option = ScannerUtility.readInt("MANAGE YOUR TASKS\n" +
                    "1. View your tasks\n" +
                    "2. Search tasks by name\n" +
                    "3. Create a new task\n" +
                    "4. Delete tasks\n" +
                    "0. Go Back\n");
            switch (option) {
                case 1:
                    break;
                case 2:
                    break;
                case 3:
                    createTask();
                    break;
                case 4:
                    break;
            }
        }
    }

    public void createTask() {
        title = ScannerUtility.readString("CREATE TASK \nWhat's the title?\n");
        description = ScannerUtility.readString("What's the description?\n");


        String priorityYN = ScannerUtility.readYorN("Priority? Y/N\n");
        if (priorityYN.equals("Y")) {
            priority = ScannerUtility.readPriority("What's the priority? \n LOW/MEDIUM/HIGH\n");
        } if  (priorityYN.equals("N")) {
            priority = Priority.MEDIUM;
        }

        String dueDateYN = ScannerUtility.readString("Does it have a due date? Y/N\n");
        if (dueDateYN.equalsIgnoreCase("Y")) {
            dueDate = ScannerUtility.readDate();
        }

        Task task = new Task(title, description, priority, dueDate);
        TaskService.getInstance().addTask(task);
        System.out.println("TASK CREATED CORRECTLY\n");
        TaskService.getInstance().getTasks().forEach(System.out::println);
    }
}
