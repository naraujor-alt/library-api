package com.biblioteca.api.dto;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record PrestamoUpdateRequest(
        @NotNull(message = "La fecha de préstamo es obligatoria")
        LocalDate fechaPrestamo,

        @NotNull(message = "La fecha de devolución es obligatoria")
        LocalDate fechaDevolucion
) {}
