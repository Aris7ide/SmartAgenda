package com.example.agenda.application.menu;

import com.example.agenda.common.utils.ScannerUtility;
import com.example.agenda.event.cli.EventMenu;
import com.example.agenda.task.cli.TaskMenu;

public class MainMenu {
    private EventMenu eventMenu;
    private TaskMenu taskMenu;
    public MainMenu(TaskMenu taskMenu, EventMenu eventMenu) {
        this.taskMenu = taskMenu;
        this.eventMenu = eventMenu;
    }
    public void start() {
        while (true) {
            int option = ScannerUtility.readInt("""
                    MANAGE YOUR EVENTS
                    1. Manage your tasks
                    2. Manage your notes
                    3. Manage your events
                    0. Go Back""");

            switch (option) {
                case 1 -> { return; }
                case 2 ->  { return; }
                case 3 -> runEventsMenu();
                case 0 -> { return; }
                default -> System.out.println("Invalid option");
            }
        }
    }

    private void runEventsMenu() {
        eventMenu.runMainMenu();
    }
}
