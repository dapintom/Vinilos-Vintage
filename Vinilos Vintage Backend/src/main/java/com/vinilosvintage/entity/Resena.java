package com.vinilosvintage.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter
@Setter
@NoArgsConstructor

@Table(name = "resenas")

public class Resena {
    @Id

    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    Producto producto;
    String nombre;
    String fotoPerfil;

    @Column(unique = true)
    String codigoDemo;

    @Column(length = 1000)
    String comentario;
    Integer calificacion;
    java.time.LocalDateTime fecha;
}
