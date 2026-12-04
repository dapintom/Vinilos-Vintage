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
@RequestMapping("/api/ordenes")
public class OrdenController {
    private final OrdenService service;
    private void permiso(HttpSession s, boolean admin) {
        Object rol = s.getAttribute("rol");
        if (rol == null) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        if (admin && !"ADMIN".equals(rol)) throw new ResponseStatusException(HttpStatus.FORBIDDEN);
    }

    @GetMapping
    public ResponseEntity<List<OrdenDTO>> listar(HttpSession s) {
        permiso(s, false);
        return ResponseEntity.ok(service.listar().stream().map(OrdenDTO::desde).toList());
    }

    @GetMapping("/{id}")
    public ResponseEntity<OrdenDTO> buscar(@PathVariable Long id, HttpSession s) {
        permiso(s, false);
        return ResponseEntity.ok(OrdenDTO.desde(service.buscar(id)));
    }

    @PostMapping
    public ResponseEntity<ResultadoCompraDTO> comprar(@Valid @RequestBody CompraDTO c) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.comprarDTO(c));
    }

}
