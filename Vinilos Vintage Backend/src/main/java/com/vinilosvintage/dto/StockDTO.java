package com.vinilosvintage.dto;

import jakarta.validation.constraints.*;

public record StockDTO(@NotNull @PositiveOrZero Integer stock) {
}
