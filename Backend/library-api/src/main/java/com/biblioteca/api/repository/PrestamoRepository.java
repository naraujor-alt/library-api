package com.biblioteca.api.repository;

import com.biblioteca.api.model.EstadoPrestamo;
import com.biblioteca.api.model.Prestamo;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;

public interface PrestamoRepository extends JpaRepository<Prestamo, Long> {

    List<Prestamo> findAllByOrderByFechaPrestamoDescIdDesc();
    List<Prestamo> findByUsuarioIdOrderByFechaPrestamoDescIdDesc(Long usuarioId);
    List<Prestamo> findByLibroIdOrderByFechaPrestamoDescIdDesc(Long libroId);
    List<Prestamo> findByEstadoPrestamoNot(EstadoPrestamo estadoPrestamo);

    boolean existsByUsuarioId(Long usuarioId);
    boolean existsByLibroId(Long libroId);
    boolean existsByEjemplarId(Long ejemplarId);

    boolean existsByUsuarioIdAndEstadoPrestamoIn(
            Long usuarioId,
            Collection<EstadoPrestamo> estados
    );

    boolean existsByUsuarioIdAndEstadoPrestamoInAndIdNot(
            Long usuarioId,
            Collection<EstadoPrestamo> estados,
            Long id
    );

    boolean existsByEjemplarIdAndEstadoPrestamoIn(
            Long ejemplarId,
            Collection<EstadoPrestamo> estados
    );

    boolean existsByEjemplarIdAndEstadoPrestamoInAndIdNot(
            Long ejemplarId,
            Collection<EstadoPrestamo> estados,
            Long id
    );
}
