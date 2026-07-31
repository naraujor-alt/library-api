package com.biblioteca.api.dto;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record PrestamoRequest(
        @NotNull(message = "El id del usuario es obligatorio")
        Long usuarioId,

        @NotNull(message = "El id del ejemplar es obligatorio")
        Long ejemplarId,

        @NotNull(message = "La fecha de préstamo es obligatoria")
        LocalDate fechaPrestamo,

        @NotNull(message = "La fecha de devolución es obligatoria")
        LocalDate fechaDevolucion
) {}
