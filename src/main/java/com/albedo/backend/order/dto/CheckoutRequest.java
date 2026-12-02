package com.albedo.backend.order.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

/** Carrito que envía el cliente al pagar. Los precios NO vienen del frontend: los calcula el servidor. */
public record CheckoutRequest(
        @NotEmpty(message = "El carrito está vacío.")
        @Size(max = 50, message = "Máximo 50 líneas por compra.")
        List<@Valid @NotNull ItemRequest> items,
        @NotNull(message = "Faltan los datos de entrega.")
        @Valid EntregaRequest entrega
) {
}
