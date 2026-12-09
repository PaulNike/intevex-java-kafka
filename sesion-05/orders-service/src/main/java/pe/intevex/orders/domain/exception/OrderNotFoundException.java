package pe.intevex.orders.domain.exception;

/** Se buscó un pedido que no existe. */
public class OrderNotFoundException extends DomainException {

    public OrderNotFoundException(String id) {
        super("No existe un pedido con id " + id);
    }
}
