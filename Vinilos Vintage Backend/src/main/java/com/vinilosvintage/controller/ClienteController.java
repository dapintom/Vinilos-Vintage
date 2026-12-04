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
@RequestMapping("/api/clientes")
public class ClienteController {
    private final ClienteService service;
    private void permiso(HttpSession s, boolean admin) {
        Object rol = s.getAttribute("rol");
        if (rol == null) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        if (admin && !"ADMIN".equals(rol)) throw new ResponseStatusException(HttpStatus.FORBIDDEN);
    }

    @GetMapping
    public ResponseEntity<List<ClienteDTO>> listar(HttpSession s) {
        permiso(s, false);
        return ResponseEntity.ok(service.listar().stream().map(ClienteDTO::desde).toList());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ClienteDTO> buscar(@PathVariable Long id, HttpSession s) {
        permiso(s, false);
        return ResponseEntity.ok(ClienteDTO.desde(service.buscar(id)));
    }

    @PostMapping
    public ResponseEntity<ClienteDTO> crear(@Valid @RequestBody ClienteDTO x, HttpSession s) {
        permiso(s, true);
        x.setId(null);
        return ResponseEntity.status(HttpStatus.CREATED).body(ClienteDTO.desde(service.guardar(x.entidad())));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ClienteDTO> editar(@PathVariable Long id, @Valid @RequestBody ClienteDTO x, HttpSession s) {
        permiso(s, true);
        service.buscar(id);
        x.setId(id);
        return ResponseEntity.ok(ClienteDTO.desde(service.guardar(x.entidad())));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> borrar(@PathVariable Long id, HttpSession s) {
        permiso(s, true);
        service.eliminar(id);
        return ResponseEntity.noContent().build();
    }

}
