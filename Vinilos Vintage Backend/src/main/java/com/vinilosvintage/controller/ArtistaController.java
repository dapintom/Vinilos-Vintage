package com.vinilosvintage.controller;

import jakarta.validation.Valid;
import com.vinilosvintage.entity.*;
import com.vinilosvintage.dto.*;
import com.vinilosvintage.service.*;
import org.springframework.web.bind.annotation.*;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import java.util.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/artistas")

public class ArtistaController {
    private final ArtistaService service;
    private void permiso(HttpSession s, boolean admin) {
        Object rol = s.getAttribute("rol");
        if (rol == null) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        if (admin && !"ADMIN".equals(rol)) throw new ResponseStatusException(HttpStatus.FORBIDDEN);
    }

    @GetMapping
    public ResponseEntity<List<ArtistaDTO>> listar(HttpSession s) {
        return ResponseEntity.ok(service.listar().stream().map(ArtistaDTO::desde).toList());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ArtistaDTO> buscar(@PathVariable Long id, HttpSession s) {
        return ResponseEntity.ok(ArtistaDTO.desde(service.buscar(id)));
    }

    @PostMapping
    public ResponseEntity<ArtistaDTO> crear(@Valid @RequestBody ArtistaDTO x, HttpSession s) {
        permiso(s, true);
        x.setId(null);
        return ResponseEntity.status(HttpStatus.CREATED).body(ArtistaDTO.desde(service.guardar(x.entidad())));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ArtistaDTO> editar(@PathVariable Long id, @Valid @RequestBody ArtistaDTO x, HttpSession s) {
        permiso(s, true);
        service.buscar(id);
        x.setId(id);
        return ResponseEntity.ok(ArtistaDTO.desde(service.guardar(x.entidad())));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> borrar(@PathVariable Long id, HttpSession s) {
        permiso(s, true);
        service.eliminar(id);
        return ResponseEntity.noContent().build();
    }

}
