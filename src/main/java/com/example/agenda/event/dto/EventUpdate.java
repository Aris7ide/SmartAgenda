package com.example.agenda.event.dto;

import com.example.agenda.event.model.EventRepetition;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.util.Optional;

public record EventUpdate(@NotNull EventRepetition repetitionType,
                          @NotNull Optional<LocalDate> repetitionDate,
                          @NotBlank String title) {
}
