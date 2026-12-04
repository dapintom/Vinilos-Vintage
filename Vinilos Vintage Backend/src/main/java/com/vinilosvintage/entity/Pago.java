package com.vinilosvintage.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter
@Setter
@NoArgsConstructor

@Table(name = "pagos")

public class Pago {
    @Id

    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    @JoinColumn(unique = true)
    Orden orden;

    @ManyToOne
    MetodoPago metodoPago;
    Integer monto;
    String estado;
    @Column(length = 4)
    private String ultimosCuatroDigitos;
}
