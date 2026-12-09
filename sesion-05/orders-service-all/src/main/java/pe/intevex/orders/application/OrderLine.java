package pe.intevex.orders.application;

/**
 * Una línea del pedido tal como la pide quien llama al caso de uso: qué SKU y cuántas unidades.
 * Vive en application para que OrderService no dependa de los DTOs de la capa web.
 */
public record OrderLine(String sku, int quantity) {
}
