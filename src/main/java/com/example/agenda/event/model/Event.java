package com.example.agenda.event.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NonNull;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;

@Data
@AllArgsConstructor
public class Event {

    @NonNull @PositiveOrZero
    private Integer id;

    @NonNull
    private EventRepetition repetitionType;

    private Optional<LocalDate> repetitionDate;

    @NonNull
    @NotBlank
    private String title;

    @NonNull
    @NotNull
    private LocalDateTime createdOn;
}
