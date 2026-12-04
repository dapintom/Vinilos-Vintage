package com.vinilosvintage.dto;

import com.vinilosvintage.entity.*;
import lombok.*;
import jakarta.validation.constraints.*;

@Data
@NoArgsConstructor

public class MetodoPagoDTO {
    private Long id;
    @NotBlank
    @Size(max = 255)
    private String nombre;
    public static MetodoPagoDTO desde(MetodoPago e) {
        if (e == null) return null;
        MetodoPagoDTO dto = new MetodoPagoDTO();
        dto.setId(e.getId());
        dto.setNombre(e.getNombre());
        return dto;
    }

    public MetodoPago entidad() {
        MetodoPago e = new MetodoPago();
        e.setId(id);
        e.setNombre(nombre);
        return e;
    }

}
