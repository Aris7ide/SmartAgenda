package com.example.agenda.task.dto;

import com.example.agenda.common.utils.Priority;
import com.example.agenda.common.utils.Status;

import java.time.LocalDateTime;
import java.util.Optional;

public record TaskResponse(Integer id, String title, String description, Priority priority,
                           Optional<LocalDateTime> dueDate, LocalDateTime createdOn, Status status) {
}
