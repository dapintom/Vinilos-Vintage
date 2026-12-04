package com.vinilosvintage.dto;

import com.vinilosvintage.entity.*;
import lombok.*;

@Data
@NoArgsConstructor

public class PagoDTO {
    private Long id;
    private OrdenDTO orden;
    private MetodoPagoDTO metodoPago;
    private Integer monto;
    private String estado;
    private String ultimosCuatroDigitos;
    public static PagoDTO desde(Pago e) {
        if (e == null) return null;
        PagoDTO dto = new PagoDTO();
        dto.setId(e.getId());
        dto.setOrden(OrdenDTO.desde(e.getOrden()));
        dto.setMetodoPago(MetodoPagoDTO.desde(e.getMetodoPago()));
        dto.setMonto(e.getMonto());
        dto.setEstado(e.getEstado());
        dto.setUltimosCuatroDigitos(e.getUltimosCuatroDigitos());
        return dto;
    }

    public Pago entidad() {
        Pago e = new Pago();
        e.setId(id);
        e.setOrden(orden == null ? null : orden.entidad());
        e.setMetodoPago(metodoPago == null ? null : metodoPago.entidad());
        e.setMonto(monto);
        e.setEstado(estado);
        e.setUltimosCuatroDigitos(ultimosCuatroDigitos);
        return e;
    }

}
