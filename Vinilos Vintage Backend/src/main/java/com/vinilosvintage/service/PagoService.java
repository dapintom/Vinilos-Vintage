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

public class PagoService {
    private final PagoRepository repo;
    public List<Pago> listar() {
        return repo.findAll();
    }

    public Pago buscar(Long id) {
        return repo.findById(id).orElseThrow(() -> new ResourceNotFoundException("Registro no encontrado"));
    }

    public Pago guardar(Pago x) {
        return repo.save(x);
    }

    public void eliminar(Long id) {
        repo.delete(buscar(id));
    }

    public Pago porOrden(Long id) {
        return repo.findByOrdenId(id).orElseThrow(() -> new ResourceNotFoundException("Pago no encontrado"));
    }

}
