package com.biblioteca.api.repository;

import com.biblioteca.api.model.Ejemplar;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;

public interface EjemplarRepository extends JpaRepository<Ejemplar, Long> {

    boolean existsByCodigoInventarioIgnoreCase(String codigoInventario);
    boolean existsByCodigoInventarioIgnoreCaseAndIdNot(String codigoInventario, Long id);

    List<Ejemplar> findByLibroIdOrderByCodigoInventarioAsc(Long libroId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select e from Ejemplar e join fetch e.libro where e.id = :id")
    Optional<Ejemplar> findByIdForUpdate(@Param("id") Long id);

    @Query("""
            select e
            from Ejemplar e
            join fetch e.libro l
            where lower(l.isbn) = lower(:isbn)
              and e.habilitado = true
              and not exists (
                  select 1
                  from Prestamo p
                  where p.ejemplar = e
                    and p.estadoPrestamo <> com.biblioteca.api.model.EstadoPrestamo.FINALIZADO
              )
            order by e.codigoInventario
            """)
    List<Ejemplar> findDisponiblesPorIsbn(@Param("isbn") String isbn);

    @Query("""
            select case when count(p) = 0 then true else false end
            from Ejemplar e
            left join Prestamo p on p.ejemplar = e
                and p.estadoPrestamo <> com.biblioteca.api.model.EstadoPrestamo.FINALIZADO
            where e.id = :ejemplarId
            group by e.id
            """)
    Optional<Boolean> isDisponible(@Param("ejemplarId") Long ejemplarId);
}
