package com.biblioteca.api.model;

import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "ejemplares", uniqueConstraints = {
        @UniqueConstraint(name = "uk_ejemplar_codigo", columnNames = "codigo_inventario")
})
public class Ejemplar {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "codigo_inventario", nullable = false, length = 60)
    private String codigoInventario;

    @Builder.Default
    @Column(nullable = false)
    private Boolean habilitado = true;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "libro_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_ejemplar_libro"))
    private Libro libro;

    @Builder.Default
    @OneToMany(mappedBy = "ejemplar", fetch = FetchType.LAZY)
    private List<Prestamo> prestamos = new ArrayList<>();
}
