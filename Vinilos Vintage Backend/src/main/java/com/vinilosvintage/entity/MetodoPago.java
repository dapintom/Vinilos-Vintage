package com.vinilosvintage.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter
@Setter
@NoArgsConstructor

@Table(name = "metodos_pago")

public class MetodoPago {

    @Id

    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    String nombre;
}
