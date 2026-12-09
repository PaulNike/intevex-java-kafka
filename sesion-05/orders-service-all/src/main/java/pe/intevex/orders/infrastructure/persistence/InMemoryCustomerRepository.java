package pe.intevex.orders.infrastructure.persistence;

import org.springframework.stereotype.Repository;
import pe.intevex.orders.application.port.CustomerRepository;
import pe.intevex.orders.domain.Customer;
import pe.intevex.orders.domain.CustomerType;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Clientes en memoria, en un LinkedHashMap para conservar el orden de inserción. */
@Repository
public class InMemoryCustomerRepository implements CustomerRepository {

    private final Map<String, Customer> customers = new LinkedHashMap<>();

    public InMemoryCustomerRepository() {
        add(new Customer("C-1", "María Rojas", "maria@correo.com", CustomerType.VIP));
        add(new Customer("C-2", "Juan Pérez", "juan@correo.com", CustomerType.NEW));
        add(new Customer("C-3", "Carla Díaz", "carla@correo.com", CustomerType.VIP));
        add(new Customer("C-4", "Luis Torres", "luis@correo.com", CustomerType.FREQUENT));
    }

    private void add(Customer customer) {
        customers.put(customer.getId(), customer);
    }

    @Override
    public List<Customer> findAll() {
        return List.copyOf(customers.values());
    }

    @Override
    public Optional<Customer> findById(String id) {
        return Optional.ofNullable(customers.get(id));
    }
}
