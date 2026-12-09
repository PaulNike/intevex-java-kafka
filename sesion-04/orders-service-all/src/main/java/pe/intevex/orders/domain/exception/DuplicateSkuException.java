package pe.intevex.orders.domain.exception;

/**
 * Ya existe un producto con ese SKU.
 * Ojo: esto NO se valida en el constructor de Product (un producto no conoce a los demás).
 * Lo valida el catálogo, que es quien tiene a todos.
 */
public class DuplicateSkuException extends DomainException {

    public DuplicateSkuException(String sku) {
        super("Ya existe un producto con SKU " + sku);
    }
}
