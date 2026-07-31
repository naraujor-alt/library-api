package com.biblioteca.api.dto;

import com.biblioteca.api.model.EstadoPrestamo;

import java.time.LocalDate;

public record PrestamoResponse(
        Long id,
        LocalDate fechaPrestamo,
        LocalDate fechaDevolucion,
        LocalDate fechaDevolucionReal,
        EstadoPrestamo estadoPrestamo,
        UsuarioResumen usuario,
        LibroResumen libro,
        EjemplarResumen ejemplar
) {
    public record UsuarioResumen(Long id, String nombre, String apellido, String email) {}
    public record LibroResumen(Long id, String titulo, String isbn, String autor) {}
    public record EjemplarResumen(Long id, String codigoInventario) {}
}
