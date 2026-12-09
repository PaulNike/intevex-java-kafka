package pe.intevex.orders.domain;

import pe.intevex.orders.discount.DiscountPolicy;
import pe.intevex.orders.domain.exception.InsufficientStockException;
import pe.intevex.orders.domain.exception.InvalidOrderStateException;
import pe.intevex.orders.domain.exception.InvalidQuantityException;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/**
 * El pedido. Es una ENTIDAD: tiene identidad (id) y su estado cambia con el tiempo.
 * Toda regla de negocio vive aquí dentro, no afuera.
 *
 * Sesión 3: cada regla rota lanza una excepción de dominio con nombre propio,
 * ya no IllegalStateException / IllegalArgumentException genéricas.
 */
public class Order {

    private final String id;
    private final Customer customer;
    private final Instant createdAt;
    private final List<OrderItem> items = new ArrayList<>();
    private OrderStatus status = OrderStatus.CREATED;

    public Order(Customer customer) {
        this.id = UUID.randomUUID().toString().substring(0, 8);
        this.customer = Objects.requireNonNull(customer, "El cliente es obligatorio");
        this.createdAt = Instant.now();
    }

    /** Solo se agregan productos mientras el pedido está en CREATED, con cantidad válida y stock suficiente. */
    public void addItem(Product product, int quantity) {
        if (status != OrderStatus.CREATED) {
            throw new InvalidOrderStateException("No se puede modificar un pedido en estado " + status);
        }
        if (quantity <= 0) {
            throw new InvalidQuantityException(quantity);
        }
        if (quantity > product.getStock()) {
            throw new InsufficientStockException(product, quantity);
        }
        items.add(OrderItem.of(product, quantity));
    }

    /** Sesión 3: el bucle for de la sesión 2 en una sola línea con map + reduce. */
    public Money subtotal() {
        return items.stream()
                .map(OrderItem::subtotal)
                .reduce(Money.zero(), Money::add);
    }

    /** Total aplicando una política de descuento. Nunca queda negativo. */
    public Money total(DiscountPolicy policy) {
        Money total = subtotal().subtract(policy.discountFor(this));
        return total.isNegative() ? Money.zero() : total;
    }

    public void confirm() {
        if (items.isEmpty()) {
            throw new InvalidOrderStateException("No se puede confirmar un pedido vacío");
        }
        changeStatus(OrderStatus.CONFIRMED);
    }

    public void markAsPaid() {
        changeStatus(OrderStatus.PAID);
    }

    public void cancel() {
        changeStatus(OrderStatus.CANCELLED);
    }

    private void changeStatus(OrderStatus next) {
        if (!status.canTransitionTo(next)) {
            throw new InvalidOrderStateException("No se puede pasar de " + status + " a " + next);
        }
        status = next;
    }

    public String getId() {
        return id;
    }

    public Customer getCustomer() {
        return customer;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public OrderStatus getStatus() {
        return status;
    }

    /** Copia de solo lectura: nadie puede agregar ítems por fuera de addItem. */
    public List<OrderItem> getItems() {
        return List.copyOf(items);
    }

    @Override
    public String toString() {
        return "Pedido %s | %s | %s | %d ítems | subtotal %s".formatted(id, customer.getFullName(), status, items.size(), subtotal());
    }
}
