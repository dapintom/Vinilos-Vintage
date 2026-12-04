package com.vinilosvintage.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter
@Setter
@NoArgsConstructor

@Table(name = "detalles_orden")

public class DetalleOrden {

    @Id

    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    Orden orden;

    @ManyToOne
    Producto producto;
    String titulo;
    String formato;
    Integer cantidad;
    Integer precioUnitario;
    Integer subtotal;
}
