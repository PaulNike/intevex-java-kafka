# 04 · DTOs y validación

[← 03 · CRUD](03-crud-productos.md) · [README](../README.md) · Siguiente: [05 · Manejo de errores →](05-manejo-de-errores.md)

---

## Dos tipos de DTO

| Tipo | Dirección | Ejemplos | Lleva validación |
|---|---|---|---|
| **Request** | Cliente → API | `CreateProductRequest`, `UpdateProductRequest`, `CreateOrderRequest`, `OrderItemRequest` | **Sí** |
| **Response** | API → Cliente | `ProductResponse`, `CustomerResponse`, `OrderResponse`, `OrderItemResponse` | No |

Todos son **records** y viven en `infrastructure/web/dto`. El dominio no los conoce.

### El mapeo

- **Request → aplicación:** el controller saca los datos del DTO y llama al servicio con tipos simples o records de la aplicación (`OrderLine`).
- **Dominio → Response:** cada response tiene un `static from(...)` que arma el JSON a partir del dominio.

```java
// OrderController: request → aplicación
List<OrderLine> lines = request.items().stream()
        .map(item -> new OrderLine(item.sku(), item.quantity()))
        .toList();
```

```java
// OrderResponse: aplicación → response
public static OrderResponse from(OrderSummary summary) {
    Order order = summary.order();
    return new OrderResponse(order.getId(), order.getCustomer().getId(), order.getCustomer().getFullName(),
            order.getStatus(), order.getItems().stream().map(OrderItemResponse::from).toList(),
            summary.subtotal().amount(), summary.discount().amount(), summary.total().amount(),
            order.getCreatedAt());
}
```

¿Por qué `OrderLine` y no pasarle `OrderItemRequest` al servicio? Porque la capa de aplicación **no debe importar nada de `infrastructure.web`**. Si mañana los pedidos llegan por Kafka, el consumidor también podrá construir `OrderLine`.

---

## Bean Validation

Las anotaciones vienen de `jakarta.validation.constraints` (dependencia `spring-boot-starter-validation`).

```java
public record CreateProductRequest(
        @NotBlank(message = "es obligatorio") String sku,
        @NotBlank(message = "es obligatorio") String name,
        @NotNull(message = "es obligatorio") @Positive(message = "debe ser mayor que 0") BigDecimal price,
        @PositiveOrZero(message = "no puede ser negativo") int stock) {
}
```

| Anotación | Falla si… | Tipos |
|---|---|---|
| `@NotNull` | es `null` | cualquiera |
| `@NotBlank` | es `null`, `""` o solo espacios | `String` |
| `@NotEmpty` | es `null` o está vacío | `String`, colecciones |
| `@Positive` | ≤ 0 | números |
| `@PositiveOrZero` | < 0 | números |
| `@Size(min, max)` | longitud fuera de rango | `String`, colecciones |
| `@Email` | no tiene formato de correo | `String` |
| `@Pattern(regexp)` | no cumple la expresión regular | `String` |

Ponemos `message` en español en cada una: es lo que verá el cliente en `errors[].message`.

### `@Positive` no revisa `null`

Casi todas las anotaciones **ignoran `null`**: lo consideran válido. Por eso `price` lleva `@NotNull` **y** `@Positive`. Sin `@NotNull`, un JSON sin `price` pasaría la validación y reventaría después en `Money.soles(null)`.

### Las anotaciones solas no hacen nada

Se revisan **solo** cuando el controller recibe el objeto con `@Valid`:

```java
@PostMapping
public ResponseEntity<ProductResponse> create(@Valid @RequestBody CreateProductRequest request) {
```

Si algo falla, Spring lanza `MethodArgumentNotValidException` **antes** de entrar al método. El servicio nunca se entera.

> En `orders-service-all`, la demo `/practica/validacion/sin-valid` muestra el mismo DTO sin `@Valid`: los datos inválidos pasan.

### Validación anidada: `List<@Valid OrderItemRequest>`

```java
public record CreateOrderRequest(
        @NotBlank(message = "es obligatorio") String customerId,
        @NotEmpty(message = "debe tener al menos un ítem") List<@Valid OrderItemRequest> items) {
}

public record OrderItemRequest(
        @NotBlank(message = "es obligatorio") String sku,
        @Positive(message = "debe ser mayor que 0") int quantity) {
}
```

| Body | Sin `@Valid` dentro de la lista | Con `List<@Valid ...>` |
|---|---|---|
| `"items": []` | 400 (`@NotEmpty`) | 400 |
| `"items": [{"sku": "", "quantity": 0}]` | **pasa** | 400 con `items[0].sku` e `items[0].quantity` |

`@Valid` en el parámetro del controller valida el objeto de primer nivel. Para que entre a cada elemento de la lista, la lista también tiene que decir `@Valid`.

### Validación en la web vs reglas del dominio

| Dónde | Qué revisa | Ejemplo |
|---|---|---|
| DTO (`@Valid`) | **Forma** de los datos | Que `quantity` sea positivo, que `sku` no esté vacío |
| Dominio | **Reglas del negocio** | Que haya stock, que el pedido pueda pasar a `CONFIRMED` |
| Servicio | Reglas que necesitan **consultar** algo | Que el SKU no exista ya |

Algunas reglas se revisan dos veces (cantidad > 0 en el DTO y en `Order.addItem`). Está bien: la web da un mensaje claro por campo; el dominio se protege aunque lo llame otra cosa que no sea la web.
