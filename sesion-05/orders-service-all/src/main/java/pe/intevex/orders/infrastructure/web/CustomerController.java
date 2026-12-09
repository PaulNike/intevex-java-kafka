package pe.intevex.orders.infrastructure.web;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pe.intevex.orders.application.CustomerService;
import pe.intevex.orders.infrastructure.web.dto.CustomerResponse;

import java.util.List;

/** Clientes (llegó con la Tarea 4). Si no existe, CustomerNotFoundException → 404. */
@RestController
@RequestMapping("/customers")
public class CustomerController {

    private final CustomerService customerService;

    public CustomerController(CustomerService customerService) {
        this.customerService = customerService;
    }

    @GetMapping
    public List<CustomerResponse> findAll() {
        return customerService.findAll().stream().map(CustomerResponse::from).toList();
    }

    @GetMapping("/{id}")
    public CustomerResponse findById(@PathVariable String id) {
        return CustomerResponse.from(customerService.getById(id));
    }
}
