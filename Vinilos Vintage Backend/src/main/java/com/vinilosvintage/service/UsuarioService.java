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

public class UsuarioService {
    private final UsuarioRepository repo;
    private final org.springframework.security.crypto.password.PasswordEncoder encoder;
    public List<Usuario> listar() {
        return repo.findAll();
    }

    public Usuario buscar(Long id) {
        return repo.findById(id).orElseThrow(() -> new ResourceNotFoundException("Registro no encontrado"));
    }

    public Usuario guardar(Usuario x) {
        return repo.save(x);
    }

    public void eliminar(Long id) {
        repo.delete(buscar(id));
    }

    public Usuario login(String correo, String clave) {
        return repo.findByCorreoIgnoreCase(correo).filter(u -> clave != null && encoder.matches(clave, u.getClave())).orElseThrow(() -> new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.UNAUTHORIZED, "Credenciales incorrectas"));
    }

    @Transactional
    public Usuario registrar(Usuario u) {
        if (u.getClave() == null || u.getClave().isBlank() || u.getCorreo() == null || !List.of("ADMIN", "VENDEDOR").contains(u.getRol())) throw new BadRequestException("Usuario inválido");
        if (repo.findByCorreoIgnoreCase(u.getCorreo()).isPresent()) throw new ConflictException("Correo ya registrado");
        u.setClave(encoder.encode(u.getClave()));
        return repo.save(u);
    }

    @Transactional
    public Usuario editar(Long id, Usuario datos, Long actor) {
        Usuario u = buscar(id);
        if (id.equals(actor) && !u.getRol().equals(datos.getRol())) throw new ConflictException("No puedes cambiar tu propio rol");
        if (repo.findByCorreoIgnoreCase(datos.getCorreo()).filter(x -> !x.getId().equals(id)).isPresent()) throw new ConflictException("Correo ya registrado");
        u.setNombre(datos.getNombre());
        u.setCorreo(datos.getCorreo());
        u.setRol(datos.getRol());
        if (datos.getClave() != null && !datos.getClave().isBlank()) u.setClave(encoder.encode(datos.getClave()));
        return repo.save(u);
    }

    @Transactional
    public void borrar(Long id, Long actor) {
        if (id.equals(actor)) throw new ConflictException("No puedes eliminar tu propia cuenta");
        repo.delete(buscar(id));
    }

}
