package com.vinilosvintage.dto;

import com.vinilosvintage.entity.*;
import lombok.*;
import jakarta.validation.constraints.*;

@Data
@NoArgsConstructor

public class ResenaDTO {
    private Long id;
    @NotNull
    private ProductoDTO producto;
    @NotBlank
    @Size(max = 255)
    private String nombre;
    private String fotoPerfil;
    private String codigoDemo;
    @NotBlank
    @Size(max = 500)
    private String comentario;
    @NotNull
    @Min(1)
    @Max(5)
    private Integer calificacion;
    private java.time.LocalDateTime fecha;
    public static ResenaDTO desde(Resena e) {
        if (e == null) return null;
        ResenaDTO dto = new ResenaDTO();
        dto.setId(e.getId());
        dto.setProducto(ProductoDTO.desde(e.getProducto()));
        dto.setNombre(e.getNombre());
        dto.setFotoPerfil(e.getFotoPerfil());
        dto.setCodigoDemo(e.getCodigoDemo());
        dto.setComentario(e.getComentario());
        dto.setCalificacion(e.getCalificacion());
        dto.setFecha(e.getFecha());
        return dto;
    }

    public Resena entidad() {
        Resena e = new Resena();
        e.setId(id);
        e.setProducto(producto == null ? null : producto.entidad());
        e.setNombre(nombre);
        e.setFotoPerfil(fotoPerfil);
        e.setCodigoDemo(codigoDemo);
        e.setComentario(comentario);
        e.setCalificacion(calificacion);
        e.setFecha(fecha);
        return e;
    }

}
