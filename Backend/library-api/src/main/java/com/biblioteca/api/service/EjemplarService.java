package com.biblioteca.api.service;

import com.biblioteca.api.dto.*;
import com.biblioteca.api.exception.*;
import com.biblioteca.api.model.*;
import com.biblioteca.api.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class EjemplarService {

    private final EjemplarRepository ejemplarRepository;
    private final LibroService libroService;
    private final PrestamoRepository prestamoRepository;
    private final PrestamoService prestamoService;

    @Transactional
    public EjemplarResponse crear(EjemplarRequest request) {
        String codigo = request.codigoInventario().trim().toUpperCase();
        if (ejemplarRepository.existsByCodigoInventarioIgnoreCase(codigo)) {
            throw new ConflictException(
                    "Ya existe un ejemplar con el código de inventario indicado."
            );
        }

        Libro libro = libroService.buscarEntidad(request.libroId());

        Ejemplar ejemplar = Ejemplar.builder()
                .codigoInventario(codigo)
                .habilitado(request.habilitado() == null || request.habilitado())
                .libro(libro)
                .build();

        Ejemplar guardado = ejemplarRepository.save(ejemplar);
        return map(guardado, true);
    }

    @Transactional(readOnly = true)
    public List<EjemplarResponse> listarPorLibro(Long libroId) {
        libroService.buscarEntidad(libroId);
        return ejemplarRepository.findByLibroIdOrderByCodigoInventarioAsc(libroId)
                .stream()
                .map(e -> map(e, disponible(e.getId())))
                .toList();
    }

    @Transactional
    public List<EjemplarResponse> listarDisponiblesPorIsbn(String isbn) {
        if (isbn == null || isbn.isBlank()) {
            throw new BusinessException("Debe indicar un ISBN.");
        }
        prestamoService.sincronizarEstados();
        return ejemplarRepository.findDisponiblesPorIsbn(isbn.replace("-", "").trim())
                .stream()
                .map(e -> map(e, true))
                .toList();
    }

    @Transactional(readOnly = true)
    public EjemplarResponse obtener(Long id) {
        Ejemplar ejemplar = buscarEntidad(id);
        return map(ejemplar, disponible(id));
    }

    @Transactional
    public EjemplarResponse actualizar(Long id, EjemplarRequest request) {
        Ejemplar ejemplar = buscarEntidad(id);
        String codigo = request.codigoInventario().trim().toUpperCase();

        if (ejemplarRepository.existsByCodigoInventarioIgnoreCaseAndIdNot(codigo, id)) {
            throw new ConflictException(
                    "Ya existe otro ejemplar con el código de inventario indicado."
            );
        }

        ejemplar.setCodigoInventario(codigo);
        ejemplar.setLibro(libroService.buscarEntidad(request.libroId()));
        if (request.habilitado() != null) {
            ejemplar.setHabilitado(request.habilitado());
        }

        Ejemplar guardado = ejemplarRepository.save(ejemplar);
        return map(guardado, disponible(id));
    }

    @Transactional
    public void eliminar(Long id) {
        Ejemplar ejemplar = buscarEntidad(id);
        if (prestamoRepository.existsByEjemplarId(id)) {
            throw new ConflictException(
                    "No se puede eliminar el ejemplar porque tiene préstamos asociados."
            );
        }
        ejemplarRepository.delete(ejemplar);
    }

    public Ejemplar buscarEntidad(Long id) {
        return ejemplarRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No se encontró el ejemplar con id " + id + "."
                ));
    }

    private boolean disponible(Long ejemplarId) {
        return ejemplarRepository.isDisponible(ejemplarId).orElse(false);
    }

    private EjemplarResponse map(Ejemplar ejemplar, boolean disponible) {
        Libro libro = ejemplar.getLibro();
        return new EjemplarResponse(
                ejemplar.getId(),
                ejemplar.getCodigoInventario(),
                ejemplar.getHabilitado(),
                libro.getId(),
                libro.getTitulo(),
                libro.getIsbn(),
                disponible && Boolean.TRUE.equals(ejemplar.getHabilitado())
        );
    }
}
