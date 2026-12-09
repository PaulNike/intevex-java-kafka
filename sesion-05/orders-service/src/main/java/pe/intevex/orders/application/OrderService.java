package pe.intevex.orders.application;

import org.springframework.stereotype.Service;
import pe.intevex.orders.application.port.CustomerRepository;
import pe.intevex.orders.application.port.OrderRepository;
import pe.intevex.orders.application.port.ProductRepository;
import pe.intevex.orders.discount.DiscountPolicy;
import pe.intevex.orders.domain.Customer;
import pe.intevex.orders.domain.Money;
import pe.intevex.orders.domain.Order;
import pe.intevex.orders.domain.Product;
import pe.intevex.orders.domain.exception.CustomerNotFoundException;
import pe.intevex.orders.domain.exception.OrderNotFoundException;
import pe.intevex.orders.domain.exception.ProductNotFoundException;

import java.util.List;

/**
 * Casos de uso de pedidos: crear, consultar, confirmar y cancelar.
 *
 * El servicio ORQUESTA: busca al cliente y los productos, y le pide al dominio (Order)
 * que haga su trabajo. Las reglas (estado, cantidad, stock) siguen viviendo en Order.
 *
 * Nota: el stock NO se descuenta aquí. De eso se encargará el servicio de inventario (sesión 8).
 */
@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final CustomerRepository customerRepository;
    private final ProductRepository productRepository;
    private final DiscountPolicy discountPolicy;

    public OrderService(OrderRepository orderRepository,
                        CustomerRepository customerRepository,
                        ProductRepository productRepository,
                        DiscountPolicy discountPolicy) {
        this.orderRepository = orderRepository;
        this.customerRepository = customerRepository;
        this.productRepository = productRepository;
        this.discountPolicy = discountPolicy;
    }

    public OrderSummary create(String customerId, List<OrderLine> lines) {
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new CustomerNotFoundException(customerId));
        Order order = new Order(customer);
        for (OrderLine line : lines) {
            Product product = productRepository.findBySku(line.sku())
                    .orElseThrow(() -> new ProductNotFoundException(line.sku()));
            order.addItem(product, line.quantity());   // Order valida cantidad y stock
        }
        orderRepository.save(order);
        return summarize(order);
    }

    public OrderSummary getById(String id) {
        return summarize(find(id));
    }

    public OrderSummary confirm(String id) {
        Order order = find(id);
        order.confirm();                               // Order valida la transición
        orderRepository.save(order);
        return summarize(order);
    }

    public OrderSummary cancel(String id) {
        Order order = find(id);
        order.cancel();
        orderRepository.save(order);
        return summarize(order);
    }

    private Order find(String id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new OrderNotFoundException(id));
    }

    /** El descuento es lo que separa el subtotal del total (el total nunca baja de 0). */
    private OrderSummary summarize(Order order) {
        Money subtotal = order.subtotal();
        Money total = order.total(discountPolicy);
        return new OrderSummary(order, subtotal, subtotal.subtract(total), total);
    }
}
