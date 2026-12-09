package pe.intevex.orders.domain.exception;

import pe.intevex.orders.domain.Product;

/** Se pidió más unidades de las que hay en stock. */
public class InsufficientStockException extends DomainException {

    private final String sku;
    private final int requested;
    private final int available;

    public InsufficientStockException(Product product, int requested) {
        super("Stock insuficiente de %s: pediste %d, hay %d".formatted(product.getName(), requested, product.getStock()));
        this.sku = product.getSku();
        this.requested = requested;
        this.available = product.getStock();
    }

    // Guardar los datos (no solo el mensaje) permite reaccionar sin "parsear" el texto.
    public String getSku() {
        return sku;
    }

    public int getRequested() {
        return requested;
    }

    public int getAvailable() {
        return available;
    }
}
