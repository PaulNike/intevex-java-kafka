package pe.intevex.orders.application.port;

import pe.intevex.orders.domain.Customer;

import java.util.List;
import java.util.Optional;

/** Puerto de salida para clientes. Mismo patrón que ProductRepository. */
public interface CustomerRepository {

    List<Customer> findAll();

    Optional<Customer> findById(String id);
}
