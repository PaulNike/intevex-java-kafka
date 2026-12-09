package pe.intevex.orders.application.port;

import pe.intevex.orders.domain.Order;

import java.util.Optional;

/** Puerto de salida para pedidos. En la sesión 6 lo implementa JPA. */
public interface OrderRepository {

    void save(Order order);

    Optional<Order> findById(String id);
}
