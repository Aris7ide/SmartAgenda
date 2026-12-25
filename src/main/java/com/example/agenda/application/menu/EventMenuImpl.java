package com.example.agenda.application.menu;

import com.example.agenda.common.utils.ScannerUtility;
import com.example.agenda.event.cli.EventMenu;
import com.example.agenda.event.cli.EventTaskMenu;
import com.example.agenda.event.dto.EventCreate;
import com.example.agenda.event.dto.EventResponse;
import com.example.agenda.event.dto.EventUpdate;
import com.example.agenda.event.model.EventRepetition;
import com.example.agenda.event.service.EventService;
import jakarta.validation.ConstraintViolationException;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public class EventMenuImpl implements EventMenu {

    private final EventService eventService;

    private final EventTaskMenu eventTaskMenu;

    public EventMenuImpl(EventService eventService, EventTaskMenu eventTaskMenu) {
        this.eventService = eventService;
        this.eventTaskMenu = eventTaskMenu;
    }

    @Override
    public void runMainMenu() {
        while (true) {
            int option = ScannerUtility.readInt("""
                    MANAGE YOUR EVENTS
                    1. View your events
                    2. Create a new event
                    3. Update an event
                    4. Delete events
                    5. Manage event tasks
                    0. Go Back""");

            switch (option) {
                case 1 -> runReadEventMenu();
                case 2 -> runCreateEventMenu();
                case 3 -> runEditEventMenu();
                case 4 -> runDeleteEventMenu();
                case 5 -> eventTaskMenu.runMainMenu();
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
        List<EventResponse> visibleEvents = eventService.findAll();

        while (true) {
            showEvents(visibleEvents);
            int option = ScannerUtility.readInt("""
                    1. Filter by date
                    2. Filter by repetition type
                    3. Show all
                    0. Back""");
            switch (option) {
                case 1 -> visibleEvents = eventService.findByDate(ScannerUtility.readDateCompact());
                case 2 -> visibleEvents = eventService.findByRepetitionType(ScannerUtility.readEventRepetition(
                        "What's the repetition?\nNONE/ANUAL/CUSTOM"));
                case 3 -> visibleEvents = eventService.findAll();
                case 0 -> { return; }
                default -> System.out.println("Invalid option");
            }
        }
    }

    private void showEvents(List<EventResponse> events) {
        System.out.println("YOUR EVENTS");
        if (events.isEmpty()) {
            System.out.println("No events found");
            return;
        }

        for (EventResponse event : events) {
            System.out.printf("[%d] %s | %s | %s%n", event.id(), event.title(),
                    event.repetitionDate().map(LocalDate::toString).orElse("No date"),
                    event.repetitionType());
        }
    }

    @Override
    public void runEditEventMenu() {
        int id = ScannerUtility.readInt("Event ID to update?");
        Optional<EventResponse> selected = eventService.findById(id);
        if (selected.isEmpty()) {
            System.out.println("No such event found");
            return;
        }

        EventResponse existing = selected.get();
        showEvents(List.of(existing));
        editEvent(existing);
    }

    private void editEvent(EventResponse existing) {
        String title = existing.title();
        Optional<LocalDate> date = existing.repetitionDate();
        EventRepetition repetition = existing.repetitionType();

        while (true) {
            int option = ScannerUtility.readInt("""
                    What do you want to update?
                    1. Title
                    2. Set date
                    3. Remove date
                    4. Repetition type
                    5. Save changes
                    0. Cancel""");
            switch (option) {
                case 1 -> title = ScannerUtility.readString("New title?");
                case 2 -> date = Optional.of(ScannerUtility.readDateCompact());
                case 3 -> date = Optional.empty();
                case 4 -> repetition = ScannerUtility.readEventRepetition(
                        "New repetition type?\nNONE/ANUAL/CUSTOM");
                case 5 -> {
                    try {
                        EventUpdate update = new EventUpdate(repetition, date, title);
                        if (eventService.update(existing.id(), update).isPresent()) {
                            System.out.println("Event updated successfully");
                        } else {
                            System.out.println("No such event found");
                        }
                        return;
                    } catch (ConstraintViolationException | IllegalArgumentException e) {
                        System.err.println(e.getMessage());
                    }
                }
                case 0 -> { return; }
                default -> System.out.println("Invalid option");
            }
        }
    }

    @Override
    public void runDeleteEventMenu() {
        int id = ScannerUtility.readInt("Event ID to delete?");
        Optional<EventResponse> selected = eventService.findById(id);
        if (selected.isEmpty()) {
            System.out.println("No such event found");
            return;
        }

        showEvents(List.of(selected.get()));
        if (ScannerUtility.readYorN("Delete this event? Y/N").equalsIgnoreCase("Y")) {
            eventService.delete(id);
            System.out.println("Event removed successfully");
        }
    }
}
