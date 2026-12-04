package com.vinilosvintage.dto;

import jakarta.validation.constraints.*;

public record LoginDTO(@NotBlank @Email String correo, @NotBlank String clave) {
}
