package pe.intevex.orders.domain;

import java.math.BigDecimal;

/**
 * Tipo de cliente: lo usamos para calcular descuentos.
 * El porcentaje de descuento vive en el propio enum (enum con comportamiento).
 */
public enum CustomerType {
    NEW,
    FREQUENT,
    VIP;

    public BigDecimal discountRate() {
        return switch (this) {
            case NEW -> BigDecimal.ZERO;
            case FREQUENT -> new BigDecimal("0.05");
            case VIP -> new BigDecimal("0.10");
        };
    }
}
