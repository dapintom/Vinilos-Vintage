package com.vinilosvintage.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter
@Setter
@NoArgsConstructor

@Table(name = "generos")

public class Genero {

    @Id

    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    String nombre;
}
