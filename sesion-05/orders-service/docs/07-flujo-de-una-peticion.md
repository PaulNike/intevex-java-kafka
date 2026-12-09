# 07 · Flujo de una petición

[← 06 · Pedidos](06-pedidos.md) · [README](../README.md) · Siguiente: [08 · Pruebas →](08-pruebas.md)

Seguimos `POST /orders` en tres escenarios: sale bien, falla la validación y falla una regla del dominio.

---

## 1. Sale bien → 201

```mermaid
sequenceDiagram
    autonumber
    participant C as Cliente
    participant D as DispatcherServlet
    participant J as Jackson
    participant V as Bean Validation
    participant OC as OrderController
    participant OS as OrderService
    participant O as Order (dominio)
    participant R as InMemoryOrderRepository
    C->>D: POST /orders + JSON
    D->>J: JSON → CreateOrderRequest
    D->>V: @Valid: revisa customerId, items y cada ítem
    V-->>D: sin errores
    D->>OC: create(request)
    OC->>OS: create("C-1", [OrderLine(KB-001,1), OrderLine(MS-002,2)])
    OS->>O: new Order(María) + addItem(...) × 2
    OS->>R: save(order)
    OS-->>OC: OrderSummary(order, 359.70, 35.97, 323.73)
    OC-->>D: 201 + Location /orders/{id} + OrderResponse
    D->>J: OrderResponse → JSON
    J-->>C: 201 Created
```

## 2. Falla la validación → 400 (el controller nunca se ejecuta)

Body: `{ "customerId": "C-1", "items": [] }`

```mermaid
sequenceDiagram
    autonumber
    participant C as Cliente
    participant D as DispatcherServlet
    participant V as Bean Validation
    participant H as GlobalExceptionHandler
    C->>D: POST /orders
    D->>V: @Valid
    V-->>D: items: "debe tener al menos un ítem"
    D->>H: MethodArgumentNotValidException
    H-->>C: 400 ProblemDetail + errors[{field: items, ...}]
```

`OrderController.create` **no llega a ejecutarse**. Ni el servicio ni el dominio se enteran.

## 3. Falla una regla del dominio → 409

Body: `{ "customerId": "C-1", "items": [ { "sku": "MS-002", "quantity": 10 } ] }`

```mermaid
sequenceDiagram
    autonumber
    participant C as Cliente
    participant OC as OrderController
    participant OS as OrderService
    participant O as Order
    participant H as GlobalExceptionHandler
    C->>OC: POST /orders (pasó @Valid: 10 es positivo)
    OC->>OS: create(...)
    OS->>O: addItem(MS-002, 10)
    O-->>OS: throw InsufficientStockException(requested 10, available 3)
    OS-->>OC: (la excepción sube)
    OC-->>H: (la excepción sube)
    H-->>C: 409 ProblemDetail + sku, requested, available
```

La excepción nace en el dominio y **sube** por el servicio y el controller sin que ninguno la atrape. Spring la entrega a `GlobalExceptionHandler`, que encuentra el `@ExceptionHandler(InsufficientStockException.class)` y arma la respuesta. El pedido **no** se guardó: `save` estaba después de `addItem`.

## Resumen: quién responde cada error

| Error | Lo detecta | ¿Se ejecuta el controller? | Código |
|---|---|---|---|
| JSON mal escrito | Jackson | No | 400 |
| Falta un campo, cantidad 0 | Bean Validation (`@Valid`) | No | 400 |
| Cliente o producto no existe | `OrderService` | Sí | 404 |
| Sin stock | `Order.addItem` | Sí | 409 |
| Confirmar un pedido cancelado | `Order.confirm` → `OrderStatus` | Sí | 409 |
