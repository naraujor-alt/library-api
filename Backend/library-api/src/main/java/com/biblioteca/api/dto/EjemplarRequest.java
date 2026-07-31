package com.biblioteca.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record EjemplarRequest(
        @NotNull(message = "El id del libro es obligatorio")
        Long libroId,

        @NotBlank(message = "El código de inventario es obligatorio")
        @Size(max = 60, message = "El código no puede superar 60 caracteres")
        String codigoInventario,

        Boolean habilitado
) {}
