package pe.intevex.orders.infrastructure.web.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

/**
 * Body de POST /orders.
 *
 * @Valid sobre la lista: sin él, Spring valida la lista (que no esté vacía) pero NO entra
 * a validar cada OrderItemRequest de adentro.
 */
public record CreateOrderRequest(
        @NotBlank(message = "es obligatorio") String customerId,
        @NotEmpty(message = "debe tener al menos un ítem") List<@Valid OrderItemRequest> items) {
}
