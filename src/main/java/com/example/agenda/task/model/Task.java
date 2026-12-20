package com.example.agenda.task.model;

import com.example.agenda.common.utils.Priority;
import com.example.agenda.common.utils.Status;
import lombok.Data;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

import java.sql.Date;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;

@Data
public class Task {
    @NonNull private Integer id;
    @NonNull private String title;
    @NonNull private String description;
    @NonNull private Priority priority;
    private final Optional<LocalDateTime> dueDate;
    @NonNull private LocalDateTime createdOn;
    @NonNull private Status status;
}
