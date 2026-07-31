package com.biblioteca.api.dto;

import jakarta.validation.constraints.*;

import java.time.LocalDate;

public record LibroRequest(
        @NotBlank(message = "El título es obligatorio")
        @Size(max = 180, message = "El título no puede superar 180 caracteres")
        String titulo,

        @NotBlank(message = "El ISBN es obligatorio")
        @Pattern(regexp = "^[0-9Xx-]{10,20}$", message = "El ISBN solo puede contener números, X y guiones")
        String isbn,

        @NotBlank(message = "La edición es obligatoria")
        @Size(max = 50, message = "La edición no puede superar 50 caracteres")
        String edicion,

        @NotNull(message = "La fecha de publicación es obligatoria")
        @PastOrPresent(message = "La fecha de publicación no puede estar en el futuro")
        LocalDate fechaPublicacion,

        @NotBlank(message = "El autor es obligatorio")
        @Size(max = 150, message = "El autor no puede superar 150 caracteres")
        String autor
) {}
