package pe.intevex.orders.infrastructure.persistence;

import org.springframework.stereotype.Repository;
import pe.intevex.orders.application.port.OrderRepository;
import pe.intevex.orders.domain.Order;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Pedidos en memoria.
 *
 * ¿Por qué ConcurrentHashMap y no HashMap? Este repositorio es un bean singleton: TODAS las peticiones
 * usan el mismo objeto al mismo tiempo. ConcurrentHashMap soporta escrituras simultáneas sin corromperse.
 */
@Repository
public class InMemoryOrderRepository implements OrderRepository {

    private final Map<String, Order> orders = new ConcurrentHashMap<>();

    @Override
    public void save(Order order) {
        orders.put(order.getId(), order);
    }

    @Override
    public Optional<Order> findById(String id) {
        return Optional.ofNullable(orders.get(id));
    }
}
