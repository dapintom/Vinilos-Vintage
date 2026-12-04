package com.vinilosvintage.dto;

import com.vinilosvintage.entity.*;
import lombok.*;

@Data
@NoArgsConstructor

public class DetalleOrdenDTO {
    private Long id;
    private OrdenDTO orden;
    private ProductoDTO producto;
    private String titulo;
    private String formato;
    private Integer cantidad;
    private Integer precioUnitario;
    private Integer subtotal;
    public static DetalleOrdenDTO desde(DetalleOrden e) {
        if (e == null) return null;
        DetalleOrdenDTO dto = new DetalleOrdenDTO();
        dto.setId(e.getId());
        dto.setOrden(OrdenDTO.desde(e.getOrden()));
        dto.setProducto(ProductoDTO.desde(e.getProducto()));
        dto.setTitulo(e.getTitulo());
        dto.setFormato(e.getFormato());
        dto.setCantidad(e.getCantidad());
        dto.setPrecioUnitario(e.getPrecioUnitario());
        dto.setSubtotal(e.getSubtotal());
        return dto;
    }

    public DetalleOrden entidad() {
        DetalleOrden e = new DetalleOrden();
        e.setId(id);
        e.setOrden(orden == null ? null : orden.entidad());
        e.setProducto(producto == null ? null : producto.entidad());
        e.setTitulo(titulo);
        e.setFormato(formato);
        e.setCantidad(cantidad);
        e.setPrecioUnitario(precioUnitario);
        e.setSubtotal(subtotal);
        return e;
    }

}
