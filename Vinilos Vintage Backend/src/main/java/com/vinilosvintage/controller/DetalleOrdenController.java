package com.vinilosvintage.controller;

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
@RequestMapping("/api/detalles-orden")

public class DetalleOrdenController {
    private final DetalleOrdenService service;
    private void permiso(HttpSession s, boolean admin) {
        Object rol = s.getAttribute("rol");
        if (rol == null) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        if (admin && !"ADMIN".equals(rol)) throw new ResponseStatusException(HttpStatus.FORBIDDEN);
    }

    @GetMapping
    public ResponseEntity<List<DetalleOrdenDTO>> listar(HttpSession s) {
        permiso(s, false);
        return ResponseEntity.ok(service.listar().stream().map(DetalleOrdenDTO::desde).toList());
    }

    @GetMapping("/{id}")
    public ResponseEntity<DetalleOrdenDTO> buscar(@PathVariable Long id, HttpSession s) {
        permiso(s, false);
        return ResponseEntity.ok(DetalleOrdenDTO.desde(service.buscar(id)));
    }

    @GetMapping("/orden/{id}")
    public ResponseEntity<List<DetalleOrdenDTO>> porOrden(@PathVariable Long id, HttpSession s) {
        permiso(s, false);
        return ResponseEntity.ok(service.porOrden(id).stream().map(DetalleOrdenDTO::desde).toList());
    }

}
