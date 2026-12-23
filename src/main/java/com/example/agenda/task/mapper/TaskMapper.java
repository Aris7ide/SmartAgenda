package com.example.agenda.task.mapper;

import com.example.agenda.task.dto.TaskCreate;
import com.example.agenda.task.dto.TaskResponse;
import com.example.agenda.task.dto.TaskUpdate;
import com.example.agenda.task.model.Task;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;
import org.mapstruct.factory.Mappers;

import java.time.LocalDateTime;

@Mapper(unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface TaskMapper {
    TaskMapper INSTANCE = Mappers.getMapper(TaskMapper.class);

    @Mapping(target = "id", constant = "0")
    @Mapping(target = "status", constant = "NOT_COMPLETED")
    @Mapping(target = "createdOn", expression = "java(java.time.LocalDateTime.now())")
    Task toEntity(TaskCreate dto);

    @Mapping(target = "id", source = "existing.id")
    @Mapping(target = "createdOn", source = "existing.createdOn")
    @Mapping(target = "status", source = "existing.status")
    @Mapping(target = "title", source = "dto.title")
    @Mapping(target = "description", source = "dto.description")
    @Mapping(target = "priority", source = "dto.priority")
    @Mapping(target = "dueDate", source = "dto.dueDate")
    Task toUpdatedEntity(Task existing, TaskUpdate dto);

    TaskResponse toResponse(Task task);
}
