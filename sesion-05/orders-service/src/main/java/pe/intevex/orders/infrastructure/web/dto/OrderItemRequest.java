package pe.intevex.orders.infrastructure.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

/** Una línea dentro de CreateOrderRequest. */
public record OrderItemRequest(
        @NotBlank(message = "es obligatorio") String sku,
        @Positive(message = "debe ser mayor que 0") int quantity) {
}
