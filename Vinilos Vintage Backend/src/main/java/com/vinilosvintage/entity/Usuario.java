package com.vinilosvintage.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter
@Setter
@NoArgsConstructor

@Table(name = "usuarios")

public class Usuario {
    @Id

    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    String nombre;

    @Column(unique = true)
    String correo;

    @com.fasterxml.jackson.annotation.JsonProperty(access = com.fasterxml.jackson.annotation.JsonProperty.Access.WRITE_ONLY)
    String clave;
    String rol;
}
