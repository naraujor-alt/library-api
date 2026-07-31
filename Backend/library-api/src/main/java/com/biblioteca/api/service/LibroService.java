package com.biblioteca.api.service;

import com.biblioteca.api.dto.*;
import com.biblioteca.api.exception.*;
import com.biblioteca.api.model.Libro;
import com.biblioteca.api.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class LibroService {

    private final LibroRepository libroRepository;
    private final PrestamoRepository prestamoRepository;

    @Transactional
    public LibroResponse crear(LibroRequest request) {
        String isbn = normalizarIsbn(request.isbn());
        if (libroRepository.existsByIsbnIgnoreCase(isbn)) {
            throw new ConflictException("Ya existe un libro con el ISBN indicado.");
        }

        Libro libro = Libro.builder()
                .titulo(request.titulo().trim())
                .isbn(isbn)
                .edicion(request.edicion().trim())
                .fechaPublicacion(request.fechaPublicacion())
                .autor(request.autor().trim())
                .build();

        return map(libroRepository.save(libro));
    }

    @Transactional(readOnly = true)
    public List<LibroResponse> listar() {
        return libroRepository.findAll(Sort.by("titulo"))
                .stream()
                .map(this::map)
                .toList();
    }

    @Transactional(readOnly = true)
    public LibroResponse obtener(Long id) {
        return map(buscarEntidad(id));
    }

    @Transactional
    public LibroResponse actualizar(Long id, LibroRequest request) {
        Libro libro = buscarEntidad(id);
        String isbn = normalizarIsbn(request.isbn());

        if (libroRepository.existsByIsbnIgnoreCaseAndIdNot(isbn, id)) {
            throw new ConflictException("Ya existe otro libro con el ISBN indicado.");
        }

        libro.setTitulo(request.titulo().trim());
        libro.setIsbn(isbn);
        libro.setEdicion(request.edicion().trim());
        libro.setFechaPublicacion(request.fechaPublicacion());
        libro.setAutor(request.autor().trim());

        return map(libroRepository.save(libro));
    }

    @Transactional
    public void eliminar(Long id) {
        Libro libro = buscarEntidad(id);
        if (prestamoRepository.existsByLibroId(id)) {
            throw new ConflictException(
                    "No se puede eliminar el libro porque tiene préstamos asociados."
            );
        }
        libroRepository.delete(libro);
    }

    public Libro buscarEntidad(Long id) {
        return libroRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No se encontró el libro con id " + id + "."
                ));
    }

    private String normalizarIsbn(String isbn) {
        return isbn.replace("-", "").trim().toUpperCase();
    }

    private LibroResponse map(Libro libro) {
        return new LibroResponse(
                libro.getId(),
                libro.getTitulo(),
                libro.getIsbn(),
                libro.getEdicion(),
                libro.getFechaPublicacion(),
                libro.getAutor(),
                libro.getEjemplares().size()
        );
    }
}
