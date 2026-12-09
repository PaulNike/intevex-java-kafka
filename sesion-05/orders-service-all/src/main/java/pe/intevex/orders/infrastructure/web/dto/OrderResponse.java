package pe.intevex.orders.infrastructure.web.dto;

import pe.intevex.orders.application.OrderSummary;
import pe.intevex.orders.domain.Order;
import pe.intevex.orders.domain.OrderStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

/** Lo que la API devuelve de un pedido, con sus montos calculados. */
public record OrderResponse(
        String id,
        String customerId,
        String customerName,
        OrderStatus status,
        List<OrderItemResponse> items,
        BigDecimal subtotal,
        BigDecimal discount,
        BigDecimal total,
        Instant createdAt) {

    public static OrderResponse from(OrderSummary summary) {
        Order order = summary.order();
        return new OrderResponse(
                order.getId(),
                order.getCustomer().getId(),
                order.getCustomer().getFullName(),
                order.getStatus(),
                order.getItems().stream().map(OrderItemResponse::from).toList(),
                summary.subtotal().amount(),
                summary.discount().amount(),
                summary.total().amount(),
                order.getCreatedAt());
    }
}
