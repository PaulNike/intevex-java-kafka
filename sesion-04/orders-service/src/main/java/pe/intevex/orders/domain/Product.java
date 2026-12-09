package pe.intevex.orders.domain;

import java.util.Objects;

/**
 * Un producto que vende la tienda.
 * Sesión 2: validamos en el constructor y definimos la igualdad por SKU.
 * Sesión 3: el precio pasa de BigDecimal a Money. El dinero SIEMPRE es Money.
 */
public class Product {

    private final String sku;
    private final String name;
    private final Money price;
    private int stock;

    public Product(String sku, String name, Money price, int stock) {
        if (sku == null || sku.isBlank()) {
            throw new IllegalArgumentException("El SKU es obligatorio");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("El nombre es obligatorio");
        }
        if (price == null || !price.isPositive()) {
            throw new IllegalArgumentException("El precio debe ser mayor a 0");
        }
        if (stock < 0) {
            throw new IllegalArgumentException("El stock no puede ser negativo");
        }
        this.sku = sku;
        this.name = name;
        this.price = price;
        this.stock = stock;
    }

    /** Método de fábrica: la firma no cambió, por eso nadie que lo usa se enteró del refactor. */
    public static Product of(String sku, String name, String price, int stock) {
        return new Product(sku, name, Money.soles(price), stock);
    }

    public String getSku() {
        return sku;
    }

    public String getName() {
        return name;
    }

    public Money getPrice() {
        return price;
    }

    public int getStock() {
        return stock;
    }

    /** Dos productos son el mismo si tienen el mismo SKU. */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Product other)) return false;
        return sku.equals(other.sku);
    }

    @Override
    public int hashCode() {
        return Objects.hash(sku);
    }

    @Override
    public String toString() {
        return "%s | %s | %s | stock %d".formatted(sku, name, price, stock);
    }
}
