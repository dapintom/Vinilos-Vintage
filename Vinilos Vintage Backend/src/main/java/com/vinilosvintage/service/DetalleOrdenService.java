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

public class DetalleOrdenService {
    private final DetalleOrdenRepository repo;
    public List<DetalleOrden> listar() {
        return repo.findAll();
    }

    public DetalleOrden buscar(Long id) {
        return repo.findById(id).orElseThrow(() -> new ResourceNotFoundException("Registro no encontrado"));
    }

    public DetalleOrden guardar(DetalleOrden x) {
        return repo.save(x);
    }

    public void eliminar(Long id) {
        repo.delete(buscar(id));
    }

    public List<DetalleOrden> porOrden(Long id) {
        return repo.findByOrdenId(id);
    }

}
