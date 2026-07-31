package com.biblioteca.api.dto;

public record EjemplarResponse(
        Long id,
        String codigoInventario,
        Boolean habilitado,
        Long libroId,
        String titulo,
        String isbn,
        boolean disponible
) {}
