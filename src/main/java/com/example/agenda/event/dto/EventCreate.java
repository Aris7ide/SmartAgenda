package com.example.agenda.event.dto;

import com.example.agenda.event.model.EventRepetition;
import jakarta.validation.constraints.NotBlank;

import java.time.LocalDate;
import java.util.Optional;

public record EventCreate(EventRepetition repetitionType, Optional<LocalDate> repetitionDate, @NotBlank String title) {
}
