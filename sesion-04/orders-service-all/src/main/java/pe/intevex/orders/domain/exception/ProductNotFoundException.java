package pe.intevex.orders.domain.exception;

/** Se buscó un SKU que no existe en el catálogo. */
public class ProductNotFoundException extends DomainException {

    public ProductNotFoundException(String sku) {
        super("No existe un producto con SKU " + sku);
    }
}
