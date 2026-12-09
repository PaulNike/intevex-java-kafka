package pe.intevex.orders.infrastructure.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;

/**
 * Lo que llega en el body de POST /products.
 *
 * Las anotaciones son de Bean Validation (jakarta.validation). No hacen nada solas:
 * se revisan cuando el controller recibe el objeto con @Valid. Si algo falla, Spring responde 400
 * sin llegar a ejecutar el método del controller.
 */
public record CreateProductRequest(
        @NotBlank(message = "es obligatorio") String sku,
        @NotBlank(message = "es obligatorio") String name,
        @NotNull(message = "es obligatorio") @Positive(message = "debe ser mayor que 0") BigDecimal price,
        @PositiveOrZero(message = "no puede ser negativo") int stock) {
}
