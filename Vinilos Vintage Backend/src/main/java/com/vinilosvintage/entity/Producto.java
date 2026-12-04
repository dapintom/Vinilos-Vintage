package com.vinilosvintage.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter
@Setter
@NoArgsConstructor

@Table(name = "productos")

public class Producto {
    @Id

    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    String titulo;
    Integer anio;
    String imagen;
    Integer precio;
    Integer stock;

    @ManyToOne
    Artista artista;
    @ManyToOne

    Categoria categoria;
    @ManyToOne

    Genero genero;
}
