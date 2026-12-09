package pe.intevex.orders.domain.exception;

/** La cantidad de un ítem debe ser mayor a 0. */
public class InvalidQuantityException extends DomainException {

    public InvalidQuantityException(int quantity) {
        super("la cantidad debe ser mayor a 0 (recibido: " + quantity + ")");
    }
}
