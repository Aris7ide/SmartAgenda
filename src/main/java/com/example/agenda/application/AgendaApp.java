package com.example.agenda.application;

import com.example.agenda.common.persistence.DatabaseConnection;
import com.example.agenda.common.persistence.DatabaseConfig;
import com.example.agenda.common.persistence.DatabaseConfigFactory;
import com.example.agenda.task.repository.TaskDao;
import com.example.agenda.infrastructure.sql.dao.task.TaskDaoJDBC;
import com.example.agenda.task.cli.TaskMenu;
import com.example.agenda.task.service.TaskService;

public class AgendaApp {

    public static void main(String[] args) {
        try {
            DatabaseConfig config = new DatabaseConfigFactory()
                    .createConfigFromResource("/application.properties", "mysql");
            DatabaseConnection connection = new DatabaseConnection(config);
            try {
                TaskDao taskDao = new TaskDaoJDBC(connection);
                TaskService taskService = new TaskService(taskDao);
                new TaskMenu(taskService).Start();
            } finally {
                connection.closeConnection();
            }
        } catch (Exception e) {
            System.err.println("An error occurred: " + e.getMessage());
        }
    }
}
