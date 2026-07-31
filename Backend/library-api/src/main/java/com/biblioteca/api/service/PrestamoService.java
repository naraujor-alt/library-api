package com.biblioteca.api.service;

import com.biblioteca.api.dto.*;
import com.biblioteca.api.exception.*;
import com.biblioteca.api.model.*;
import com.biblioteca.api.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class PrestamoService {

    private static final Set<EstadoPrestamo> ESTADOS_ABIERTOS = EnumSet.of(
            EstadoPrestamo.PROGRAMADO,
            EstadoPrestamo.ACTIVO,
            EstadoPrestamo.VENCIDO
    );

    private final PrestamoRepository prestamoRepository;
    private final UsuarioRepository usuarioRepository;
    private final EjemplarRepository ejemplarRepository;

    @Transactional
    public PrestamoResponse registrar(PrestamoRequest request) {
        validarFechas(request.fechaPrestamo(), request.fechaDevolucion());
        sincronizarEstadosInterno();

        Usuario usuario = usuarioRepository.findById(request.usuarioId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No se encontró el usuario con id " + request.usuarioId() + "."
                ));

        Ejemplar ejemplar = ejemplarRepository.findByIdForUpdate(request.ejemplarId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No se encontró el ejemplar con id " + request.ejemplarId() + "."
                ));

        if (!Boolean.TRUE.equals(ejemplar.getHabilitado())) {
            throw new BusinessException("El ejemplar se encuentra inhabilitado.");
        }

        if (prestamoRepository.existsByUsuarioIdAndEstadoPrestamoIn(
                usuario.getId(), ESTADOS_ABIERTOS)) {
            throw new ConflictException(
                    "El usuario ya tiene un préstamo abierto. Debe finalizarlo antes de registrar otro."
            );
        }

        if (prestamoRepository.existsByEjemplarIdAndEstadoPrestamoIn(
                ejemplar.getId(), ESTADOS_ABIERTOS)) {
            throw new ConflictException("El ejemplar seleccionado no está disponible.");
        }

        Prestamo prestamo = Prestamo.builder()
                .fechaPrestamo(request.fechaPrestamo())
                .fechaDevolucion(request.fechaDevolucion())
                .usuario(usuario)
                .libro(ejemplar.getLibro())
                .ejemplar(ejemplar)
                .build();

        prestamo.actualizarEstado(LocalDate.now());

        return map(prestamoRepository.save(prestamo));
    }

    @Transactional
    public List<PrestamoResponse> listar() {
        sincronizarEstadosInterno();
        return prestamoRepository.findAllByOrderByFechaPrestamoDescIdDesc()
                .stream()
                .map(this::map)
                .toList();
    }

    @Transactional
    public PrestamoResponse obtener(Long id) {
        sincronizarEstadosInterno();
        return map(buscarEntidad(id));
    }

    @Transactional
    public List<PrestamoResponse> listarPorUsuario(Long usuarioId) {
        sincronizarEstadosInterno();
        if (!usuarioRepository.existsById(usuarioId)) {
            throw new ResourceNotFoundException(
                    "No se encontró el usuario con id " + usuarioId + "."
            );
        }
        return prestamoRepository.findByUsuarioIdOrderByFechaPrestamoDescIdDesc(usuarioId)
                .stream()
                .map(this::map)
                .toList();
    }

    @Transactional
    public List<PrestamoResponse> listarPorLibro(Long libroId) {
        sincronizarEstadosInterno();
        return prestamoRepository.findByLibroIdOrderByFechaPrestamoDescIdDesc(libroId)
                .stream()
                .map(this::map)
                .toList();
    }

    @Transactional
    public PrestamoResponse actualizar(Long id, PrestamoUpdateRequest request) {
        validarFechas(request.fechaPrestamo(), request.fechaDevolucion());
        sincronizarEstadosInterno();

        Prestamo prestamo = buscarEntidad(id);
        if (prestamo.getFechaDevolucionReal() != null) {
            throw new BusinessException(
                    "No se pueden modificar las fechas de un préstamo finalizado."
            );
        }

        if (prestamoRepository.existsByUsuarioIdAndEstadoPrestamoInAndIdNot(
                prestamo.getUsuario().getId(), ESTADOS_ABIERTOS, id)) {
            throw new ConflictException(
                    "El usuario tiene otro préstamo abierto."
            );
        }

        if (prestamoRepository.existsByEjemplarIdAndEstadoPrestamoInAndIdNot(
                prestamo.getEjemplar().getId(), ESTADOS_ABIERTOS, id)) {
            throw new ConflictException(
                    "El ejemplar tiene otro préstamo abierto."
            );
        }

        prestamo.setFechaPrestamo(request.fechaPrestamo());
        prestamo.setFechaDevolucion(request.fechaDevolucion());
        prestamo.actualizarEstado(LocalDate.now());

        return map(prestamoRepository.save(prestamo));
    }

    @Transactional
    public PrestamoResponse devolver(Long id) {
        Prestamo prestamo = buscarEntidad(id);

        if (prestamo.getFechaDevolucionReal() != null) {
            throw new BusinessException("El préstamo ya se encuentra finalizado.");
        }

        prestamo.setFechaDevolucionReal(LocalDate.now());
        prestamo.actualizarEstado(LocalDate.now());

        return map(prestamoRepository.save(prestamo));
    }

    @Transactional
    public void eliminar(Long id) {
        prestamoRepository.delete(buscarEntidad(id));
    }

    @Scheduled(cron = "0 0 0 * * *", zone = "America/Bogota")
    @Transactional
    public void sincronizarEstadosProgramado() {
        sincronizarEstadosInterno();
    }

    @Transactional
    public void sincronizarEstados() {
        sincronizarEstadosInterno();
    }

    private void sincronizarEstadosInterno() {
        LocalDate hoy = LocalDate.now();
        List<Prestamo> abiertos = prestamoRepository
                .findByEstadoPrestamoNot(EstadoPrestamo.FINALIZADO);

        boolean cambio = false;
        for (Prestamo prestamo : abiertos) {
            EstadoPrestamo anterior = prestamo.getEstadoPrestamo();
            prestamo.actualizarEstado(hoy);
            if (anterior != prestamo.getEstadoPrestamo()) {
                cambio = true;
            }
        }

        if (cambio) {
            prestamoRepository.saveAll(abiertos);
        }
    }

    private void validarFechas(LocalDate fechaPrestamo, LocalDate fechaDevolucion) {
        if (fechaDevolucion.isBefore(fechaPrestamo)) {
            throw new BusinessException(
                    "La fecha de devolución no puede ser anterior a la fecha de préstamo."
            );
        }
    }

    private Prestamo buscarEntidad(Long id) {
        return prestamoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No se encontró el préstamo con id " + id + "."
                ));
    }

    private PrestamoResponse map(Prestamo prestamo) {
        Usuario usuario = prestamo.getUsuario();
        Libro libro = prestamo.getLibro();
        Ejemplar ejemplar = prestamo.getEjemplar();

        return new PrestamoResponse(
                prestamo.getId(),
                prestamo.getFechaPrestamo(),
                prestamo.getFechaDevolucion(),
                prestamo.getFechaDevolucionReal(),
                prestamo.getEstadoPrestamo(),
                new PrestamoResponse.UsuarioResumen(
                        usuario.getId(),
                        usuario.getNombre(),
                        usuario.getApellido(),
                        usuario.getEmail()
                ),
                new PrestamoResponse.LibroResumen(
                        libro.getId(),
                        libro.getTitulo(),
                        libro.getIsbn(),
                        libro.getAutor()
                ),
                new PrestamoResponse.EjemplarResumen(
                        ejemplar.getId(),
                        ejemplar.getCodigoInventario()
                )
        );
    }
}
