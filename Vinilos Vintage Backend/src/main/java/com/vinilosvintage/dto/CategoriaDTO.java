package com.vinilosvintage.dto;

import com.vinilosvintage.entity.*;
import lombok.*;
import jakarta.validation.constraints.*;

@Data
@NoArgsConstructor

public class CategoriaDTO {
    private Long id;
    @NotBlank
    @Size(max = 255)
    private String nombre;
    public static CategoriaDTO desde(Categoria e) {
        if (e == null) return null;
        CategoriaDTO dto = new CategoriaDTO();
        dto.setId(e.getId());
        dto.setNombre(e.getNombre());
        return dto;
    }

    public Categoria entidad() {
        Categoria e = new Categoria();
        e.setId(id);
        e.setNombre(nombre);
        return e;
    }

}
