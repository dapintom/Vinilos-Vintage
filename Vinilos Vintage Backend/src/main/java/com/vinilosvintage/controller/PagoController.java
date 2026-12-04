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
@RequestMapping("/api/pagos")
public class PagoController {
    private final PagoService service;
    private void permiso(HttpSession s, boolean admin) {
        Object rol = s.getAttribute("rol");
        if (rol == null) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        if (admin && !"ADMIN".equals(rol)) throw new ResponseStatusException(HttpStatus.FORBIDDEN);
    }

    @GetMapping
    public ResponseEntity<List<PagoDTO>> listar(HttpSession s) {
        permiso(s, false);
        return ResponseEntity.ok(service.listar().stream().map(PagoDTO::desde).toList());
    }

    @GetMapping("/{id}")
    public ResponseEntity<PagoDTO> buscar(@PathVariable Long id, HttpSession s) {
        permiso(s, false);
        return ResponseEntity.ok(PagoDTO.desde(service.buscar(id)));
    }

    @GetMapping("/orden/{id}")
    public ResponseEntity<PagoDTO> porOrden(@PathVariable Long id, HttpSession s) {
        permiso(s, false);
        return ResponseEntity.ok(PagoDTO.desde(service.porOrden(id)));
    }

}
