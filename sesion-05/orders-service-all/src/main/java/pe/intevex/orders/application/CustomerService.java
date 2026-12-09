package pe.intevex.orders.application;

import org.springframework.stereotype.Service;
import pe.intevex.orders.application.port.CustomerRepository;
import pe.intevex.orders.domain.Customer;
import pe.intevex.orders.domain.exception.CustomerNotFoundException;

import java.util.List;

/** Casos de uso de clientes (llegó con la Tarea 4). */
@Service
public class CustomerService {

    private final CustomerRepository customerRepository;

    public CustomerService(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    public List<Customer> findAll() {
        return customerRepository.findAll();
    }

    /** Sesión 5: si no existe, CustomerNotFoundException → 404. */
    public Customer getById(String id) {
        return customerRepository.findById(id)
                .orElseThrow(() -> new CustomerNotFoundException(id));
    }
}
