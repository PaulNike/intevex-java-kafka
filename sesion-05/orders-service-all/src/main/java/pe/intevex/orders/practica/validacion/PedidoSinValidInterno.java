package pe.intevex.orders.practica.validacion;

import jakarta.validation.constraints.NotEmpty;
import pe.intevex.orders.infrastructure.web.dto.OrderItemRequest;

import java.util.List;

/** Igual que CreateOrderRequest, pero SIN @Valid en los elementos de la lista. */
public record PedidoSinValidInterno(@NotEmpty(message = "debe tener al menos un ítem") List<OrderItemRequest> items) {
}
