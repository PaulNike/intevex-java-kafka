# Tarea 5 · Pagar pedidos, filtrar y ajustar stock

**Entrega:** jueves 17 de diciembre, antes de las 7:00 p.m., por Google Classroom (pega el link de tu repo).

En clase completamos la API: CRUD de productos, pedidos con `POST /orders`, validación con `@Valid` y un manejador global de errores que responde siempre con `ProblemDetail`. En esta tarea agregas el **pago** de un pedido usando el `PaymentMethod` sellado que construiste en la sesión 3, consultas de pedidos y un endpoint `PATCH` para el stock. Cada endpoint nuevo tiene que responder bien **y también fallar bien**.

Trabaja sobre tu copia de `orders-service` de la sesión 5.

---

## Parte 1 · Pagar un pedido

`POST /orders/{id}/pay` recibe el medio de pago, marca el pedido como `PAID` y devuelve el comprobante.

El body cambia según el tipo:

```json
{ "type": "YAPE", "phone": "987654321" }
{ "type": "CARD", "brand": "VISA", "lastFourDigits": "4242" }
{ "type": "TRANSFER", "bank": "BCP", "operationNumber": "000123" }
```

Respuesta para el pedido VIP de clase (1 KB-001 + 2 MS-002, total 323.73) pagado con tarjeta:

```json
{
  "orderId": "a1b2c3d4",
  "status": "PAID",
  "method": "VISA terminada en 4242",
  "total": 323.73,
  "commission": 11.33,
  "totalCharged": 335.06
}
```

Construye:

| Clase | Qué hace |
|---|---|
| `infrastructure/web/dto/PaymentRequest` | Record con `type` (`@NotBlank`) y los campos opcionales `phone`, `brand`, `lastFourDigits`, `bank`, `operationNumber`. Tiene un método `toPaymentMethod()` que devuelve un `Card`, `Yape` o `BankTransfer` |
| `application/PaymentReceipt` | Record con el `OrderSummary`, el `PaymentMethod` y la `commission` |
| `OrderService.pay(String id, PaymentMethod method)` | Busca el pedido, llama a `order.markAsPaid()`, lo guarda y calcula la comisión con `PaymentDescriber.commission` |
| `infrastructure/web/dto/PaymentResponse` | Record con el JSON de arriba. `method` sale de `PaymentDescriber.describe` |
| `OrderController` | `@PostMapping("/{id}/pay")` con `@Valid @RequestBody PaymentRequest` |

Reglas:

- `toPaymentMethod()` usa un **`switch` con flecha** sobre `type`. Un tipo desconocido (`"PLIN"`) o un campo faltante para ese tipo (Yape sin `phone`) lanza `IllegalArgumentException` con un mensaje claro: el handler ya lo convierte en 400.
- **El servicio recibe un `PaymentMethod`, no el DTO.** La capa de aplicación no conoce los records de la web.
- `totalCharged` es `total + commission`, calculado con `Money.add`.
- No toques `GlobalExceptionHandler` para esta parte: los errores ya están cubiertos. Comprueba cuáles salen:

| Petición | Respuesta |
|---|---|
| Pedido `CONFIRMED` + tarjeta | 200 · comisión 11.33 |
| Pedido `CONFIRMED` + Yape | 200 · comisión 0.00, `method`: `Yape al 987***321` |
| Pedido `CREATED` (sin confirmar) | 409 · No se puede pasar de CREATED a PAID |
| Pedido ya pagado, pagar de nuevo | 409 |
| `{ "type": "PLIN" }` | 400 · Datos inválidos |
| `{ "type": "YAPE" }` sin `phone` | 400 · Datos inválidos |
| `{ }` sin `type` | 400 · con `errors[0].field = type` |
| Pedido `zzz` | 404 |

---

## Parte 2 · Consultar pedidos

### 1. `GET /orders` y `GET /orders?status=PAID`

Sin parámetro devuelve todos los pedidos; con `status`, solo los de ese estado. Agrega `findAll()` a `OrderRepository` e impleméntalo en `InMemoryOrderRepository`.

> Pista: `@RequestParam(required = false) OrderStatus status`. Spring convierte el texto `PAID` al enum por ti.

Prueba `GET /orders?status=PAGADO`. ¿Qué responde? Agrega en `GlobalExceptionHandler` un `@ExceptionHandler(MethodArgumentTypeMismatchException.class)` que responda **400** con el título `Parámetro inválido` y un `detail` como:

```
El parámetro 'status' no acepta el valor 'PAGADO'
```

### 2. `GET /customers/{id}/orders`

Los pedidos de un cliente. Si el cliente no existe, **404** (aunque no tenga pedidos, un cliente que existe responde `[]`, no 404).

| Petición | Respuesta |
|---|---|
| `GET /customers/C-1/orders` | 200 · los pedidos de María |
| `GET /customers/C-2/orders` (sin pedidos) | 200 · `[]` |
| `GET /customers/C-99/orders` | 404 |

---

## Parte 3 · Ajustar el stock con `PATCH`

`PATCH /products/{sku}/stock` suma o resta unidades al stock:

```json
{ "delta": 5 }     →  entran 5 unidades
{ "delta": -2 }    →  salen 2 unidades
```

Responde el `ProductResponse` actualizado.

| Petición | Respuesta |
|---|---|
| `MS-002` (stock 3) + `{ "delta": 5 }` | 200 · stock 8, `stockLevel` pasa de `LOW` a `AVAILABLE` |
| `MS-002` + `{ "delta": -20 }` | 409 · Stock insuficiente, con `requested` y `available` |
| `{ "delta": 0 }` | 400 · Datos inválidos |
| `{ }` sin `delta` | 400 · con `errors[0].field = delta` |
| `XX-999` | 404 |

Reglas:

- `StockAdjustmentRequest` es un record con `@NotNull Integer delta`. ¿Por qué `Integer` y no `int`? Pruébalo con las dos.
- La lógica va en `ProductService.adjustStock(String sku, int delta)`. Como `Product` no tiene setter de stock, crea un `Product` nuevo con el stock calculado y guárdalo, igual que en `update`.
- Si el resultado quedaría negativo, lanza la `InsufficientStockException` que ya existe. Si `delta` es 0, `InvalidQuantityException`.

---

## Parte 4 · Pruebas

En `OrdersServiceApplicationTests` agrega pruebas para los casos de las tablas. Como mínimo:

- Pagar con tarjeta un pedido confirmado: `commission` 11.33 y `totalCharged` 335.06.
- Pagar con Yape: `commission` 0.00.
- Pagar un pedido sin confirmar: 409.
- Tipo de pago desconocido: 400.
- `GET /orders?status=PAID` devuelve solo los pagados.
- `GET /orders?status=PAGADO`: 400 con título `Parámetro inválido`.
- `GET /customers/C-99/orders`: 404.
- `PATCH` de stock: suma, resta por encima del stock (409) y `delta` 0 (400).

> Para encadenar pasos (crear → confirmar → pagar), lee el `id` de la respuesta con `JsonPath.read(...)`, como en la prueba `confirmaYNoPermiteVolverACancelarUnPedidoCancelado` de clase.

`mvn clean verify` debe terminar en **BUILD SUCCESS**. Agrega también las peticiones nuevas a `requests.http`.

---

## Responde en comentarios

1. ¿Por qué el controller convierte `PaymentRequest` en `PaymentMethod` antes de llamar al servicio, en vez de pasarle el DTO a `OrderService`?
2. `PaymentDescriber` no tiene `default` en su `switch`. Si mañana agregas `Plin` como cuarto medio de pago, ¿qué te avisa el compilador y en qué archivos?
3. Pagar un pedido sin confirmar responde 409 y pagar con `type: "PLIN"` responde 400. ¿Qué diferencia hay entre los dos errores?
4. ¿Por qué el ajuste de stock es `PATCH` y no `PUT`?

---

## Qué se revisa

- Los endpoints responden lo que piden las tablas, incluidos los errores, con su código HTTP y en formato `ProblemDetail`.
- Ningún controller tiene `try/catch`: los errores se traducen en `GlobalExceptionHandler`.
- La aplicación (`OrderService`, `ProductService`) no importa nada de `infrastructure.web`.
- Los montos se calculan con `Money`, nunca con `double`.
- Las pruebas pasan con `mvn clean verify` y `requests.http` tiene las peticiones nuevas.
- Las respuestas a las preguntas están en comentarios en el código.

## Extra opcional

Haz que `toPaymentMethod()` valide el formato: `phone` de 9 dígitos que empiece con 9, `lastFourDigits` de 4 dígitos. Responde 400 con un mensaje que diga qué campo falló.
