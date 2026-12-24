package com.example.agenda.application.menu;

import com.example.agenda.common.utils.ScannerUtility;
import com.example.agenda.event.cli.EventMenu;
import com.example.agenda.event.dto.EventCreate;
import com.example.agenda.event.dto.EventResponse;
import com.example.agenda.event.model.EventRepetition;
import com.example.agenda.event.service.EventService;
import com.example.agenda.event.service.EventServiceImpl;

import java.time.LocalDate;
import java.util.Optional;

public class EventMenuImpl implements EventMenu {

    private final EventService eventService;

    public EventMenuImpl(EventService eventService) {
        this.eventService = eventService;
    }

    @Override
    public void runMainMenu() {
        while (true) {
            int option = ScannerUtility.readInt("""
                    MANAGE YOUR EVENTS
                    1. View your events
                    2. Create a new event
                    3. Update a event
                    4. Delete events
                    0. Go Back""");

            switch (option) {
                case 1 -> { return; }
                case 2 -> runCreateEventMenu();
                case 3 -> { return; }
                case 4 -> { return; }
                case 0 -> { return; }
                default -> System.out.println("Invalid option");
            }
        }
    }

    @Override
    public void runCreateEventMenu() {
        Optional<LocalDate> repetitionDate = Optional.empty();

        String title = ScannerUtility.readString("CREATE TASK\nWhat's the title?");

        EventRepetition eventRepetition = EventRepetition.NONE;
        if (ScannerUtility.readYorN("Repetition? Y/N").equalsIgnoreCase("Y")) {
            eventRepetition = ScannerUtility.readEventRepetition("What's the repetition?\nNONE/ANUAL/CUSTOM");

            System.out.println("Enter the repetition date:");
            repetitionDate = Optional.of(ScannerUtility.readDate());
        }

        EventCreate eventCreate = new EventCreate(eventRepetition, repetitionDate, title);
        EventResponse eventResponse = eventService.create(eventCreate);
        System.out.println("Event created successfully (ID: " + eventResponse.id() + ")");
    }

    @Override
    public void runReadEventMenu() {

    }

    @Override
    public void runEditEventMenu() {

    }

    @Override
    public void runDeleteEventMenu() {

    }
}
