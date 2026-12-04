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
@RequestMapping("/api/usuarios")
public class UsuarioController {
    private final UsuarioService service;
    private void permiso(HttpSession s, boolean admin) {
        Object rol = s.getAttribute("rol");
        if (rol == null) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        if (admin && !"ADMIN".equals(rol)) throw new ResponseStatusException(HttpStatus.FORBIDDEN);
    }

    @GetMapping
    public ResponseEntity<List<UsuarioDTO>> listar(HttpSession s) {
        permiso(s, true);
        return ResponseEntity.ok(service.listar().stream().map(UsuarioDTO::desde).toList());
    }

    @GetMapping("/{id}")
    public ResponseEntity<UsuarioDTO> buscar(@PathVariable Long id, HttpSession s) {
        permiso(s, true);
        return ResponseEntity.ok(UsuarioDTO.desde(service.buscar(id)));
    }

    @PostMapping("/login")
    public ResponseEntity<UsuarioDTO> login(@Valid @RequestBody LoginDTO x, HttpSession s) {
        Usuario u = service.login(x.correo(), x.clave());
        s.setAttribute("rol", u.getRol());
        s.setAttribute("usuarioId", u.getId());
        return ResponseEntity.ok(UsuarioDTO.desde(u));
    }

    @GetMapping("/sesion")
    public ResponseEntity<UsuarioDTO> sesion(HttpSession s) {
        permiso(s, false);
        return ResponseEntity.ok(UsuarioDTO.desde(service.buscar((Long) s.getAttribute("usuarioId"))));
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(HttpSession s) {
        s.invalidate();
        return ResponseEntity.noContent().build();
    }

    @PostMapping
    public ResponseEntity<UsuarioDTO> crear(@Valid @RequestBody UsuarioDTO u, HttpSession s) {
        permiso(s, true);
        u.setId(null);
        return ResponseEntity.status(HttpStatus.CREATED).body(UsuarioDTO.desde(service.registrar(u.entidad())));
    }

    @PutMapping("/{id}")
    public ResponseEntity<UsuarioDTO> editar(@PathVariable Long id, @Valid @RequestBody UsuarioDTO u, HttpSession s) {
        permiso(s, true);
        return ResponseEntity.ok(UsuarioDTO.desde(service.editar(id, u.entidad(), (Long) s.getAttribute("usuarioId"))));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> borrar(@PathVariable Long id, HttpSession s) {
        permiso(s, true);
        service.borrar(id, (Long) s.getAttribute("usuarioId"));
        return ResponseEntity.noContent().build();
    }

}
