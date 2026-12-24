package com.example.agenda.event.repository;

import com.example.agenda.common.GenericRepository;
import com.example.agenda.event.model.Event;

import java.util.List;
import java.util.Optional;

public class EventRepository implements GenericRepository<Event, Integer> {

    private final EventDao eventDao;

    public EventRepository(EventDao eventDao) {
        this.eventDao = eventDao;
    }

    @Override
    public Event save(Event entity) {
        return eventDao.save(entity);
    }

    @Override
    public Event update(Event entity) {
        return eventDao.update(entity);
    }

    @Override
    public void delete(Event entity) {
        eventDao.delete(entity);
    }

    @Override
    public Optional<Event> findById(Integer integer) {
        return eventDao.findById(integer);
    }

    @Override
    public List<Event> findAll() {
        return eventDao.findAll();
    }
}
