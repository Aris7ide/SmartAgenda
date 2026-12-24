package com.example.agenda.event.service;

import com.example.agenda.event.dto.EventCreate;
import com.example.agenda.event.dto.EventResponse;
import com.example.agenda.event.dto.EventUpdate;
import com.example.agenda.event.model.EventRepetition;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface EventService {

     <T> void validateDto(T dto);

    EventResponse create(EventCreate dto);

    Optional<EventResponse> findById(int id);

    List<EventResponse> findAll();

    List<EventResponse> findByDate(LocalDate date);

    List<EventResponse> findByRepetitionType(EventRepetition repetitionType);

    List<EventResponse> findByTitle(String title);

    Optional<EventResponse> update(int id, EventUpdate dto);

    boolean delete(int id);
}
