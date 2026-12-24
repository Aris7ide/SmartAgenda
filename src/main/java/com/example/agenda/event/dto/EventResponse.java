package com.example.agenda.event.dto;

import com.example.agenda.event.model.EventRepetition;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;

public record EventResponse(@Positive Integer id, EventRepetition repetitionType,
                            Optional<LocalDate> repetitionDate, @NotBlank String title,
                            @NotNull LocalDateTime createdOn) {
}
