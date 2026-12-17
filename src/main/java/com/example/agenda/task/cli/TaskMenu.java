package com.example.agenda.task.cli;

import com.example.agenda.common.utils.Priority;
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


    public void taskMenuStart() {
        System.out.println("CREATE TASK \n"+
                "What's the title?");
        title = scanner.nextLine();

        System.out.println("What's the description?");
        description = scanner.nextLine();

        System.out.println("What's the priority? \n" +
                "LOW/MEDIUM/HIGH");
        priority = Priority.valueOf(scanner.nextLine());

        System.out.println("Does it have a due date? Y/N");
        String dueDateYN = scanner.nextLine();

        if (dueDateYN.equals("Y")) {
            System.out.println("What's the due date? YYYY/MM/DD");
            dueDate = LocalDate.parse(scanner.nextLine(), DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        }

        Task task = new Task(title, description, priority, dueDate);
        TaskService.getInstance().addTask(task);
        System.out.println("TASK CREATED CORRECTLY\n");
        TaskService.getInstance().getTasks().forEach(System.out::println);
    }
}
