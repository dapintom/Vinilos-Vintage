package com.vinilosvintage.dto;

import jakarta.validation.constraints.*;

public record ItemCompraDTO(@NotNull @Positive Long productoId, @NotNull @Min(1) @Max(1000) Integer cantidad) {
}
