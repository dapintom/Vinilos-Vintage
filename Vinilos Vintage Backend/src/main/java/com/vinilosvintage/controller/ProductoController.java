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
@RequestMapping("/api/productos")
public class ProductoController {
    private final ProductoService service;
    private void permiso(HttpSession s, boolean admin) {
        Object rol = s.getAttribute("rol");
        if (rol == null) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        if (admin && !"ADMIN".equals(rol)) throw new ResponseStatusException(HttpStatus.FORBIDDEN);
    }

    @GetMapping
    public ResponseEntity<List<ProductoDTO>> listar(HttpSession s) {
        return ResponseEntity.ok(service.listar().stream().map(ProductoDTO::desde).toList());
    }

    @GetMapping("/populares")
    public ResponseEntity<List<ProductoDTO>> populares() {
        return ResponseEntity.ok(service.populares().stream().map(ProductoDTO::desde).toList());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProductoDTO> buscar(@PathVariable Long id, HttpSession s) {
        return ResponseEntity.ok(ProductoDTO.desde(service.buscar(id)));
    }

    @PostMapping
    public ResponseEntity<ProductoDTO> crear(@Valid @RequestBody ProductoDTO x, HttpSession s) {
        permiso(s, true);
        x.setId(null);
        return ResponseEntity.status(HttpStatus.CREATED).body(ProductoDTO.desde(service.guardar(x.entidad())));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProductoDTO> editar(@PathVariable Long id, @Valid @RequestBody ProductoDTO x, HttpSession s) {
        permiso(s, true);
        service.buscar(id);
        x.setId(id);
        return ResponseEntity.ok(ProductoDTO.desde(service.guardar(x.entidad())));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> borrar(@PathVariable Long id, HttpSession s) {
        permiso(s, true);
        service.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/stock")
    public ResponseEntity<ProductoDTO> stock(@PathVariable Long id, @Valid @RequestBody StockDTO x, HttpSession s) {
        permiso(s, true);
        Producto p = service.buscar(id);
        Integer stock = x.stock();
        if (stock == null || stock<0) throw new com.vinilosvintage.exception.BadRequestException("Stock inválido");
        p.setStock(stock);
        return ResponseEntity.ok(ProductoDTO.desde(service.guardar(p)));
    }

}
