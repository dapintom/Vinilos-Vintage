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

public class CategoriaService {
    private final CategoriaRepository repo;
    public List<Categoria> listar() {
        return repo.findAll();
    }

    public Categoria buscar(Long id) {
        return repo.findById(id).orElseThrow(() -> new ResourceNotFoundException("Registro no encontrado"));
    }

    public Categoria guardar(Categoria x) {
        return repo.save(x);
    }

    public void eliminar(Long id) {
        repo.delete(buscar(id));
    }

}
