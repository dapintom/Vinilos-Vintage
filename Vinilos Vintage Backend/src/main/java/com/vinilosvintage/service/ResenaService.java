package com.vinilosvintage.service;

import com.vinilosvintage.entity.*;
import com.vinilosvintage.repository.*;
import com.vinilosvintage.exception.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor

public class ResenaService {
    private final ResenaRepository repo;
    private final ProductoRepository productos;
    public List<Resena> listar() {
        return repo.findAll();
    }

    public Resena buscar(Long id) {
        return repo.findById(id).orElseThrow(() -> new ResourceNotFoundException("Registro no encontrado"));
    }

    public Resena guardar(Resena x) {
        return repo.save(x);
    }

    public void eliminar(Long id) {
        repo.delete(buscar(id));
    }

    public List<Resena> porProducto(Long id) {
        return repo.findByProductoId(id);
    }

    public Resena publicar(Resena x) {
        if (x.getCalificacion() == null || x.getCalificacion()<1 || x.getCalificacion()> 5 || x.getComentario() == null || x.getComentario().isBlank() || x.getNombre() == null || x.getNombre().isBlank() || x.getProducto() == null || x.getProducto().getId() == null) throw new BadRequestException("Reseña inválida");
        x.setId(null);
        x.setCodigoDemo(null);
        x.setFotoPerfil("/imagenes/perfiles/default.svg");
        x.setProducto(productos.findById(x.getProducto().getId()).orElseThrow(() -> new ResourceNotFoundException("Producto no encontrado")));
        x.setFecha(java.time.LocalDateTime.now());
        return repo.save(x);
    }

}
