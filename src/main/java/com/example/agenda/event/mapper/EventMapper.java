package com.example.agenda.event.mapper;

import com.example.agenda.event.dto.EventCreate;
import com.example.agenda.event.dto.EventResponse;
import com.example.agenda.event.model.Event;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;
import org.mapstruct.factory.Mappers;


@Mapper(unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface EventMapper {
    EventMapper INSTANCE = Mappers.getMapper(EventMapper.class);

    @Mapping(target = "id", constant = "0")
    @Mapping(target = "createdOn", expression = "java(java.time.LocalDateTime.now())")
    Event toEntity(EventCreate dto);

    EventResponse toResponse(Event event);
}