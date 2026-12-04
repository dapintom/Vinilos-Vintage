package com.vinilosvintage.dto;

import com.vinilosvintage.entity.*;
import lombok.*;
import jakarta.validation.constraints.*;

@Data
@NoArgsConstructor

public class GeneroDTO {
    private Long id;
    @NotBlank
    @Size(max = 255)
    private String nombre;
    public static GeneroDTO desde(Genero e) {
        if (e == null) return null;
        GeneroDTO dto = new GeneroDTO();
        dto.setId(e.getId());
        dto.setNombre(e.getNombre());
        return dto;
    }

    public Genero entidad() {
        Genero e = new Genero();
        e.setId(id);
        e.setNombre(nombre);
        return e;
    }

}
