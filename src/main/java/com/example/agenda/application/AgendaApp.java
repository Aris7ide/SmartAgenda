package com.example.agenda.application;

import com.example.agenda.application.menu.EventMenuImpl;
import com.example.agenda.application.menu.MainMenu;
import com.example.agenda.application.menu.EventTaskMenuImpl;
import com.example.agenda.common.persistence.DatabaseConnection;
import com.example.agenda.common.persistence.DatabaseConfig;
import com.example.agenda.common.persistence.DatabaseConfigFactory;
import com.example.agenda.event.cli.EventMenu;
import com.example.agenda.event.cli.EventTaskMenu;
import com.example.agenda.event.repository.EventDao;
import com.example.agenda.event.repository.EventRepository;
import com.example.agenda.event.service.EventService;
import com.example.agenda.event.service.EventServiceImpl;
import com.example.agenda.event.task.service.EventTaskService;
import com.example.agenda.event.task.service.EventTaskServiceImpl;
import com.example.agenda.infrastructure.sql.dao.event.EventDaoJDBC;
import com.example.agenda.infrastructure.sql.dao.event.EventTaskDaoJDBC;
import com.example.agenda.task.repository.TaskDao;
import com.example.agenda.infrastructure.sql.dao.task.TaskDaoJDBC;
import com.example.agenda.task.cli.TaskMenu;
import com.example.agenda.task.service.TaskService;

public class AgendaApp {

    public static void main(String[] args) {
        DatabaseConnection connection = null;
        try {
            connection = initDatabase();
            MainMenu mainMenu = initMainMenu(connection);
            mainMenu.start();
        }
        catch (Exception e) {
            System.err.println("An error occurred: " + e.getClass().getName() + ": " + e.getMessage());
        }
        finally {
            if (connection != null) {
                connection.closeConnection();
            }
        }
    }

    private static DatabaseConnection initDatabase() {
        DatabaseConfig config = new DatabaseConfigFactory()
                .createConfigFromResource("/application.properties", "mysql");
        return new DatabaseConnection(config);
    }

    private static MainMenu initMainMenu(DatabaseConnection connection) {
        TaskDao taskDao = new TaskDaoJDBC(connection);
        TaskService taskService = new TaskService(taskDao);
        TaskMenu taskMenu = new TaskMenu(taskService);

        EventDao eventDao = new EventDaoJDBC(connection);
        EventRepository eventRepository = new EventRepository(eventDao);
        EventService eventService = new EventServiceImpl(eventRepository);
        EventTaskService eventTaskService = new EventTaskServiceImpl(
                new EventTaskDaoJDBC(connection), eventRepository, taskDao);
        EventTaskMenu eventTaskMenu = new EventTaskMenuImpl(eventTaskService, taskService);
        EventMenu eventMenu = new EventMenuImpl(eventService, eventTaskMenu);

        return new MainMenu(taskMenu, eventMenu);
    }
}
