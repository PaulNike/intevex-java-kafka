package pe.intevex.orders.infrastructure.web;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pe.intevex.orders.application.OrderLine;
import pe.intevex.orders.application.OrderService;
import pe.intevex.orders.application.OrderSummary;
import pe.intevex.orders.infrastructure.web.dto.CreateOrderRequest;
import pe.intevex.orders.infrastructure.web.dto.OrderResponse;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    /** Traducimos el DTO de entrada (web) a OrderLine (aplicación) antes de llamar al servicio. */
    @PostMapping
    public ResponseEntity<OrderResponse> create(@Valid @RequestBody CreateOrderRequest request) {
        List<OrderLine> lines = request.items().stream()
                .map(item -> new OrderLine(item.sku(), item.quantity()))
                .toList();
        OrderSummary summary = orderService.create(request.customerId(), lines);
        return ResponseEntity
                .created(URI.create("/orders/" + summary.order().getId()))
                .body(OrderResponse.from(summary));
    }

    @GetMapping("/{id}")
    public OrderResponse findById(@PathVariable String id) {
        return OrderResponse.from(orderService.getById(id));
    }

    /** Una acción sobre el pedido: POST a una sub-ruta con el verbo (confirm, cancel). */
    @PostMapping("/{id}/confirm")
    public OrderResponse confirm(@PathVariable String id) {
        return OrderResponse.from(orderService.confirm(id));
    }

    @PostMapping("/{id}/cancel")
    public OrderResponse cancel(@PathVariable String id) {
        return OrderResponse.from(orderService.cancel(id));
    }
}
