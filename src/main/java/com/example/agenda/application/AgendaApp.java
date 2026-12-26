package com.example.agenda.application;

import com.example.agenda.task.cli.TaskMenu;
import com.example.agenda.task.service.TaskService;

public class AgendaApp {

    public void main(String[] args) {

        TaskMenu taskMenu = new TaskMenu();

        // MENU CREATE TASK ARIS
        taskMenu.Start();
    }
}
