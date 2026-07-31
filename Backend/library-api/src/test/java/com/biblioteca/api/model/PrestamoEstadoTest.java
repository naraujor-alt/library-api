package com.biblioteca.api.model;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PrestamoEstadoTest {

    private final LocalDate hoy = LocalDate.of(2026, 7, 30);

    @Test
    void debeSerProgramadoCuandoTodaviaNoInicia() {
        Prestamo prestamo = Prestamo.builder()
                .fechaPrestamo(hoy.plusDays(1))
                .fechaDevolucion(hoy.plusDays(10))
                .build();

        assertEquals(EstadoPrestamo.PROGRAMADO, prestamo.calcularEstado(hoy));
    }

    @Test
    void debeSerActivoDentroDelRangoDeFechas() {
        Prestamo prestamo = Prestamo.builder()
                .fechaPrestamo(hoy.minusDays(1))
                .fechaDevolucion(hoy.plusDays(10))
                .build();

        assertEquals(EstadoPrestamo.ACTIVO, prestamo.calcularEstado(hoy));
    }

    @Test
    void debeSerVencidoDespuesDeLaFechaLimite() {
        Prestamo prestamo = Prestamo.builder()
                .fechaPrestamo(hoy.minusDays(20))
                .fechaDevolucion(hoy.minusDays(1))
                .build();

        assertEquals(EstadoPrestamo.VENCIDO, prestamo.calcularEstado(hoy));
    }

    @Test
    void debeSerFinalizadoCuandoExisteDevolucionReal() {
        Prestamo prestamo = Prestamo.builder()
                .fechaPrestamo(hoy.minusDays(5))
                .fechaDevolucion(hoy.plusDays(5))
                .fechaDevolucionReal(hoy)
                .build();

        assertEquals(EstadoPrestamo.FINALIZADO, prestamo.calcularEstado(hoy));
    }
}
