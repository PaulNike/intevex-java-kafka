package pe.intevex.orders.domain.exception;

/** Se buscó un cliente que no existe. */
public class CustomerNotFoundException extends DomainException {

    public CustomerNotFoundException(String id) {
        super("No existe un cliente con id " + id);
    }
}
