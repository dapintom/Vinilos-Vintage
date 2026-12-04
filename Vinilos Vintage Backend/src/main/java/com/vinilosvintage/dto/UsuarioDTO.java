package com.vinilosvintage.dto;

import com.vinilosvintage.entity.*;
import lombok.*;
import jakarta.validation.constraints.*;

@Data
@NoArgsConstructor

public class UsuarioDTO {
    private Long id;
    @NotBlank
    @Size(max = 255)
    private String nombre;
    @NotBlank
    @Email
    @Size(max = 255)
    private String correo;
    @com.fasterxml.jackson.annotation.JsonProperty(access = com.fasterxml.jackson.annotation.JsonProperty.Access.WRITE_ONLY)
    @Size(max = 72)
    private String clave;
    @NotBlank
    @Pattern(regexp = "ADMIN|VENDEDOR")
    private String rol;
    public static UsuarioDTO desde(Usuario e) {
        if (e == null) return null;
        UsuarioDTO dto = new UsuarioDTO();
        dto.setId(e.getId());
        dto.setNombre(e.getNombre());
        dto.setCorreo(e.getCorreo());
        dto.setRol(e.getRol());
        return dto;
    }

    public Usuario entidad() {
        Usuario e = new Usuario();
        e.setId(id);
        e.setNombre(nombre);
        e.setCorreo(correo);
        e.setClave(clave);
        e.setRol(rol);
        return e;
    }

}
