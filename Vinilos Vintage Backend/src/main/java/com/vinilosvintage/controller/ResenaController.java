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
@RequestMapping("/api/resenas")
public class ResenaController {
    private final ResenaService service;
    private void permiso(HttpSession s, boolean admin) {
        Object rol = s.getAttribute("rol");
        if (rol == null) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        if (admin && !"ADMIN".equals(rol)) throw new ResponseStatusException(HttpStatus.FORBIDDEN);
    }

    @GetMapping
    public ResponseEntity<List<ResenaDTO>> listar(HttpSession s) {
        return ResponseEntity.ok(service.listar().stream().map(ResenaDTO::desde).toList());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ResenaDTO> buscar(@PathVariable Long id, HttpSession s) {
        return ResponseEntity.ok(ResenaDTO.desde(service.buscar(id)));
    }

    @GetMapping("/producto/{id}")
    public ResponseEntity<List<ResenaDTO>> porProducto(@PathVariable Long id) {
        return ResponseEntity.ok(service.porProducto(id).stream().map(ResenaDTO::desde).toList());
    }

    @PostMapping
    public ResponseEntity<ResenaDTO> publicar(@Valid @RequestBody ResenaDTO x) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ResenaDTO.desde(service.publicar(x.entidad())));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> borrar(@PathVariable Long id, HttpSession s) {
        permiso(s, true);
        service.eliminar(id);
        return ResponseEntity.noContent().build();
    }

}
