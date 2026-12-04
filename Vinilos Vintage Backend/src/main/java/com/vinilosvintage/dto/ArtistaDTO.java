package com.vinilosvintage.dto;

import com.vinilosvintage.entity.*;
import lombok.*;
import jakarta.validation.constraints.*;

@Data
@NoArgsConstructor

public class ArtistaDTO {
    private Long id;
    @NotBlank
    @Size(max = 255)
    private String nombre;
    public static ArtistaDTO desde(Artista e) {
        if (e == null) return null;
        ArtistaDTO dto = new ArtistaDTO();
        dto.setId(e.getId());
        dto.setNombre(e.getNombre());
        return dto;
    }

    public Artista entidad() {
        Artista e = new Artista();
        e.setId(id);
        e.setNombre(nombre);
        return e;
    }

}
