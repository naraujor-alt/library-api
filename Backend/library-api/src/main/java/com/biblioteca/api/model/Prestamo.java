package com.biblioteca.api.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "prestamos", indexes = {
        @Index(name = "idx_prestamo_usuario", columnList = "usuario_id"),
        @Index(name = "idx_prestamo_libro", columnList = "libro_id"),
        @Index(name = "idx_prestamo_ejemplar", columnList = "ejemplar_id"),
        @Index(name = "idx_prestamo_estado", columnList = "estado_prestamo")
})
public class Prestamo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "fecha_prestamo", nullable = false)
    private LocalDate fechaPrestamo;

    @Column(name = "fecha_devolucion", nullable = false)
    private LocalDate fechaDevolucion;

    @Column(name = "fecha_devolucion_real")
    private LocalDate fechaDevolucionReal;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado_prestamo", nullable = false, length = 20)
    private EstadoPrestamo estadoPrestamo;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_prestamo_usuario"))
    private Usuario usuario;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "libro_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_prestamo_libro"))
    private Libro libro;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ejemplar_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_prestamo_ejemplar"))
    private Ejemplar ejemplar;

    public EstadoPrestamo calcularEstado(LocalDate fechaActual) {
        if (fechaDevolucionReal != null) {
            return EstadoPrestamo.FINALIZADO;
        }
        if (fechaActual.isBefore(fechaPrestamo)) {
            return EstadoPrestamo.PROGRAMADO;
        }
        if (fechaActual.isAfter(fechaDevolucion)) {
            return EstadoPrestamo.VENCIDO;
        }
        return EstadoPrestamo.ACTIVO;
    }

    public void actualizarEstado(LocalDate fechaActual) {
        this.estadoPrestamo = calcularEstado(fechaActual);
    }
}
