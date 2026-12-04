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

public class ProductoService {
    private final ProductoRepository repo;
    private final DetalleOrdenRepository detalles;
    public List<Producto> populares() {
        return detalles.populares(org.springframework.data.domain.PageRequest.of(0, 6)).stream().map(repo::findById).flatMap(Optional::stream).toList();
    }

    private final ArtistaRepository artistas;
    private final CategoriaRepository categorias;
    private final GeneroRepository generos;
    public List<Producto> listar() {
        return repo.findAll();
    }

    public Producto buscar(Long id) {
        return repo.findById(id).orElseThrow(() -> new ResourceNotFoundException("Registro no encontrado"));
    }

    @Transactional
    public Producto guardar(Producto x) {
        if (x.getArtista() == null || x.getArtista().getId() == null || x.getCategoria() == null || x.getCategoria().getId() == null || x.getGenero() == null || x.getGenero().getId() == null) throw new BadRequestException("Selecciona artista, categoría y género");
        x.setArtista(artistas.findById(x.getArtista().getId()).orElseThrow(() -> new ResourceNotFoundException("Artista no encontrado")));
        x.setCategoria(categorias.findById(x.getCategoria().getId()).orElseThrow(() -> new ResourceNotFoundException("Categoría no encontrada")));
        x.setGenero(generos.findById(x.getGenero().getId()).orElseThrow(() -> new ResourceNotFoundException("Género no encontrado")));
        return repo.save(x);
    }

    public void eliminar(Long id) {
        repo.delete(buscar(id));
    }

}
