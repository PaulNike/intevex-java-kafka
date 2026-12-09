package pe.intevex.orders.discount;

import pe.intevex.orders.domain.Money;
import pe.intevex.orders.domain.Order;

/** NEW 0%, FREQUENT 5%, VIP 10%. Sesión 3: el porcentaje lo da el propio CustomerType. */
public class CustomerTypeDiscount implements DiscountPolicy {

    @Override
    public Money discountFor(Order order) {
        var rate = order.getCustomer().getType().discountRate();
        return order.subtotal().percentage(rate);
    }
}
