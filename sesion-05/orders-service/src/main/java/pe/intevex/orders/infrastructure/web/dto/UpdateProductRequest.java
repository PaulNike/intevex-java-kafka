package pe.intevex.orders.infrastructure.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;

/** Body de PUT /products/{sku}. El SKU no va aquí: viene en la URL y no se puede cambiar. */
public record UpdateProductRequest(
        @NotBlank(message = "es obligatorio") String name,
        @NotNull(message = "es obligatorio") @Positive(message = "debe ser mayor que 0") BigDecimal price,
        @PositiveOrZero(message = "no puede ser negativo") int stock) {
}
