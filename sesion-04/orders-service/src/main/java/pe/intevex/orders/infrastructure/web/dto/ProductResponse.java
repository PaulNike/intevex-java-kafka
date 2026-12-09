package pe.intevex.orders.infrastructure.web.dto;

import pe.intevex.orders.domain.Product;
import pe.intevex.orders.domain.StockLevel;

import java.math.BigDecimal;

/**
 * Lo que la API devuelve de un producto (DTO = Data Transfer Object).
 *
 * ¿Por qué no devolver Product directamente?
 *  - El JSON es un CONTRATO con quien consume la API: si mañana cambia el dominio,
 *    el contrato no tiene por qué romperse.
 *  - Elegimos qué mostrar y cómo (precio y moneda por separado, nivel de stock calculado).
 *
 * Es un record: Jackson lo convierte a JSON usando sus componentes.
 */
public record ProductResponse(
        String sku,
        String name,
        BigDecimal price,
        String currency,
        int stock,
        StockLevel stockLevel) {

    public static ProductResponse from(Product product) {
        return new ProductResponse(
                product.getSku(),
                product.getName(),
                product.getPrice().amount(),
                product.getPrice().currency(),
                product.getStock(),
                StockLevel.of(product.getStock()));
    }
}
