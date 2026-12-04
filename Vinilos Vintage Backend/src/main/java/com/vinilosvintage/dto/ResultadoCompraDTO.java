package com.vinilosvintage.dto;

public record ResultadoCompraDTO(OrdenDTO orden, java.util.List<DetalleOrdenDTO> detalles, PagoDTO pago) {
}
