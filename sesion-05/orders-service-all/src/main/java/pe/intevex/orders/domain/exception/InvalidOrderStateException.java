package pe.intevex.orders.domain.exception;

/** La operación no está permitida en el estado actual del pedido. */
public class InvalidOrderStateException extends DomainException {

    public InvalidOrderStateException(String message) {
        super(message);
    }
}
