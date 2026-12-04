package com.vinilosvintage.dto;

import com.vinilosvintage.entity.*;
import lombok.*;
import jakarta.validation.constraints.*;

@Data
@NoArgsConstructor

public class ClienteDTO {
    private Long id;
    @NotBlank
    @Size(max = 255)
    private String nombre;
    @NotBlank
    @Email
    @Size(max = 255)
    private String correo;
    @Size(max = 255)
    private String telefono;
    @Size(max = 255)
    private String direccion;
    public static ClienteDTO desde(Cliente e) {
        if (e == null) return null;
        ClienteDTO dto = new ClienteDTO();
        dto.setId(e.getId());
        dto.setNombre(e.getNombre());
        dto.setCorreo(e.getCorreo());
        dto.setTelefono(e.getTelefono());
        dto.setDireccion(e.getDireccion());
        return dto;
    }

    public Cliente entidad() {
        Cliente e = new Cliente();
        e.setId(id);
        e.setNombre(nombre);
        e.setCorreo(correo);
        e.setTelefono(telefono);
        e.setDireccion(direccion);
        return e;
    }

}
