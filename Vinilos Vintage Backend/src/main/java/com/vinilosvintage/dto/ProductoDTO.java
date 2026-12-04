package com.vinilosvintage.dto;

import com.vinilosvintage.entity.*;
import lombok.*;
import jakarta.validation.constraints.*;

@Data
@NoArgsConstructor

public class ProductoDTO {
    private Long id;
    @NotBlank
    @Size(max = 255)
    private String titulo;
    @Positive
    private Integer anio;
    private String imagen;
    @NotNull
    @Positive
    private Integer precio;
    @NotNull
    @PositiveOrZero
    private Integer stock;
    @NotNull
    private ArtistaDTO artista;
    @NotNull
    private CategoriaDTO categoria;
    @NotNull
    private GeneroDTO genero;
    public static ProductoDTO desde(Producto e) {
        if (e == null) return null;
        ProductoDTO dto = new ProductoDTO();
        dto.setId(e.getId());
        dto.setTitulo(e.getTitulo());
        dto.setAnio(e.getAnio());
        dto.setImagen(e.getImagen());
        dto.setPrecio(e.getPrecio());
        dto.setStock(e.getStock());
        dto.setArtista(ArtistaDTO.desde(e.getArtista()));
        dto.setCategoria(CategoriaDTO.desde(e.getCategoria()));
        dto.setGenero(GeneroDTO.desde(e.getGenero()));
        return dto;
    }

    public Producto entidad() {
        Producto e = new Producto();
        e.setId(id);
        e.setTitulo(titulo);
        e.setAnio(anio);
        e.setImagen(imagen);
        e.setPrecio(precio);
        e.setStock(stock);
        e.setArtista(artista == null ? null : artista.entidad());
        e.setCategoria(categoria == null ? null : categoria.entidad());
        e.setGenero(genero == null ? null : genero.entidad());
        return e;
    }

}
