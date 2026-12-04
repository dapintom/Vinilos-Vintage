package com.vinilosvintage.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter
@Setter
@NoArgsConstructor

@Table(name = "clientes")

public class Cliente {

    @Id

    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    String nombre;
    String correo;
    String telefono;
    String direccion;
}
