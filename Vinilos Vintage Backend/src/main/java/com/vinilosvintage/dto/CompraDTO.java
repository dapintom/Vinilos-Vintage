package com.vinilosvintage.dto;

import jakarta.validation.constraints.*;
import jakarta.validation.Valid;

public record CompraDTO(@NotNull @Valid ClienteDTO cliente, @NotNull @Positive Long metodoPagoId, @NotNull @Pattern(regexp = "[0-9]{4}") String ultimosCuatroDigitos, @NotEmpty java.util.List<@NotNull @Valid ItemCompraDTO> items) {
}
