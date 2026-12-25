package com.example.agenda.event.service;

import com.example.agenda.common.exception.EntityNotFound;
import com.example.agenda.common.utils.AnnotationValidator;
import com.example.agenda.event.dto.EventCreate;
import com.example.agenda.event.dto.EventResponse;
import com.example.agenda.event.dto.EventUpdate;
import com.example.agenda.event.mapper.EventMapper;
import com.example.agenda.event.model.Event;
import com.example.agenda.event.model.EventRepetition;
import com.example.agenda.event.repository.EventRepository;
import org.mapstruct.factory.Mappers;

import java.time.LocalDate;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

public class EventServiceImpl implements EventService {
    private final EventRepository eventRepository;
    private final AnnotationValidator validator;
    private final EventMapper mapper;

    public EventServiceImpl(EventRepository eventRepository) {
        this.eventRepository = eventRepository;
        validator = AnnotationValidator.getInstance();
        mapper = Mappers.getMapper(EventMapper.class);
    }

    @Override
    public <T> void validateDto(T dto) {
        validator.validate(dto);
    }

    @Override
    public EventResponse create(EventCreate dto) {
        validateDto(dto);
        Event toAdd = mapper.toEntity(dto);
        validateDto(toAdd);
        return mapper.toResponse(eventRepository.save(toAdd));
    }

    @Override
    public Optional<EventResponse> findById(int id) {
        return eventRepository.findById(id).map(mapper::toResponse);
    }

    @Override
    public List<EventResponse> findAll() {
        return eventRepository.findAll().stream()
                .map(mapper::toResponse)
                .toList();
    }

    @Override
    public List<EventResponse> findByDate(LocalDate date) {
        return eventRepository.findAll().stream()
                .filter(event -> event.getRepetitionDate().filter(date::equals).isPresent())
                .map(mapper::toResponse)
                .toList();
    }

    @Override
    public List<EventResponse> findByRepetitionType(EventRepetition repetitionType) {
        return eventRepository.findAll().stream()
                .filter(event -> event.getRepetitionType() == repetitionType)
                .map(mapper::toResponse)
                .toList();
    }

    @Override
    public List<EventResponse> findByTitle(String title) {
        return List.of();
    }

    @Override
    public Optional<EventResponse> update(int id, EventUpdate dto) {
        Optional<Event> selected = eventRepository.findById(id);
        if (selected.isEmpty()) {
            return Optional.empty();
        }

        validateDto(dto);
        Event event = selected.get();
        if (!dto.repetitionDate().equals(event.getRepetitionDate())
                && dto.repetitionDate().filter(date -> !date.isAfter(LocalDate.now())).isPresent()) {
            throw new IllegalArgumentException("A new event date must be after today");
        }

        event.setTitle(dto.title());
        event.setRepetitionDate(dto.repetitionDate());
        event.setRepetitionType(dto.repetitionType());

        return Optional.of(mapper.toResponse(eventRepository.update(event)));
    }

    @Override
    public void delete(int id) {
        Optional<Event> event = eventRepository.findById(id);
        if (event.isEmpty()) {
            throw new EntityNotFound("Event with id " + id + " does not exist in the database.");
        }
        eventRepository.delete(event.get());
    }
}
