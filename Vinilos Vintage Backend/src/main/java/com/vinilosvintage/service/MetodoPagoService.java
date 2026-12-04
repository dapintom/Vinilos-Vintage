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

public class MetodoPagoService {
    private final MetodoPagoRepository repo;
    public List<MetodoPago> listar() {
        return repo.findAll();
    }

    public MetodoPago buscar(Long id) {
        return repo.findById(id).orElseThrow(() -> new ResourceNotFoundException("Registro no encontrado"));
    }

    public MetodoPago guardar(MetodoPago x) {
        return repo.save(x);
    }

    public void eliminar(Long id) {
        repo.delete(buscar(id));
    }

}
