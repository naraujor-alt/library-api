package com.biblioteca.api.controller;

import com.biblioteca.api.dto.*;
import com.biblioteca.api.service.EjemplarService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/ejemplares")
@RequiredArgsConstructor
public class EjemplarController {

    private final EjemplarService ejemplarService;

    @PostMapping
    public ResponseEntity<EjemplarResponse> crear(@Valid @RequestBody EjemplarRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ejemplarService.crear(request));
    }

    @GetMapping("/{id}")
    public EjemplarResponse obtener(@PathVariable Long id) {
        return ejemplarService.obtener(id);
    }

    @GetMapping("/libro/{libroId}")
    public List<EjemplarResponse> listarPorLibro(@PathVariable Long libroId) {
        return ejemplarService.listarPorLibro(libroId);
    }

    @GetMapping("/disponibles")
    public List<EjemplarResponse> listarDisponibles(@RequestParam String isbn) {
        return ejemplarService.listarDisponiblesPorIsbn(isbn);
    }

    @PutMapping("/{id}")
    public EjemplarResponse actualizar(
            @PathVariable Long id,
            @Valid @RequestBody EjemplarRequest request) {
        return ejemplarService.actualizar(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id) {
        ejemplarService.eliminar(id);
    }
}
