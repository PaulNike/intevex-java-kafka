package pe.intevex.orders.infrastructure.web.dto;

import pe.intevex.orders.domain.OrderItem;

import java.math.BigDecimal;

public record OrderItemResponse(String sku, String name, BigDecimal unitPrice, int quantity, BigDecimal subtotal) {

    public static OrderItemResponse from(OrderItem item) {
        return new OrderItemResponse(
                item.sku(),
                item.name(),
                item.unitPrice().amount(),
                item.quantity(),
                item.subtotal().amount());
    }
}
