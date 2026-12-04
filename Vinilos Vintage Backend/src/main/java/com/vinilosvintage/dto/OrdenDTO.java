package com.vinilosvintage.dto;

import com.vinilosvintage.entity.*;
import lombok.*;

@Data
@NoArgsConstructor

public class OrdenDTO {
    private Long id;
    private ClienteDTO cliente;
    private java.time.LocalDateTime fecha;
    private Integer total;
    private String estado;
    public static OrdenDTO desde(Orden e) {
        if (e == null) return null;
        OrdenDTO dto = new OrdenDTO();
        dto.setId(e.getId());
        dto.setCliente(ClienteDTO.desde(e.getCliente()));
        dto.setFecha(e.getFecha());
        dto.setTotal(e.getTotal());
        dto.setEstado(e.getEstado());
        return dto;
    }

    public Orden entidad() {
        Orden e = new Orden();
        e.setId(id);
        e.setCliente(cliente == null ? null : cliente.entidad());
        e.setFecha(fecha);
        e.setTotal(total);
        e.setEstado(estado);
        return e;
    }

}
