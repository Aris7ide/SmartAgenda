package com.example.agenda.task.dto;

import com.example.agenda.common.utils.Priority;

import java.time.LocalDateTime;
import java.util.Optional;

public record TaskCreate(String title, String description, Priority priority, Optional<LocalDateTime> dueDate) {
}
