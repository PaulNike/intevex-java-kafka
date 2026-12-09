package pe.intevex.orders.application;

import pe.intevex.orders.domain.Money;
import pe.intevex.orders.domain.Order;

/** Un pedido junto con sus montos ya calculados: subtotal, descuento y total. */
public record OrderSummary(Order order, Money subtotal, Money discount, Money total) {
}
