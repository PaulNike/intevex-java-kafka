# Tarea 4 · Consultas y un recurso nuevo en la API

**Entrega:** sábado 12 de diciembre, antes de las 7:00 p.m., por Google Classroom (pega el link de tu repo).

En clase levantamos `orders-service` con dos endpoints de productos. En esta tarea agregas consultas nuevas, construyes tú mismo el flujo completo de un recurso nuevo, **clientes**, pasando por todas las capas (puerto, adaptador, servicio, controller y DTO), y juntas productos y clientes para calcular el **precio de un producto para cada cliente**.

Trabaja sobre tu copia de `orders-service` de la sesión 4.

---

## Parte 1 · Consultas de productos

Agrega estos tres métodos a `ProductService`, usando **streams** sobre `productRepository.findAll()`, y expónlos en `ProductController`:

### 1. `GET /products?maxPrice=200`

Productos con precio **menor o igual** al indicado. Si no se envía `maxPrice`, devuelve todos, como hasta ahora.

```
GET /products?maxPrice=200   →  KB-001 (199.90) y MS-002 (79.90)
GET /products                →  los 4 productos
```

> Pista: `@RequestParam(required = false) BigDecimal maxPrice`. Para comparar `BigDecimal` usa `compareTo`, nunca `equals`.

### 2. `GET /products/in-stock`

Solo los productos con stock mayor a 0. Responde 3 productos: todos menos HS-004.

### 3. `GET /products/stock-levels`

Los SKUs agrupados por nivel de stock, en el orden del enum `StockLevel`:

```json
{
  "OUT_OF_STOCK": ["HS-004"],
  "LOW": ["MS-002", "MN-003"],
  "AVAILABLE": ["KB-001"]
}
```

> Pista: `Collectors.groupingBy` con un `EnumMap`, como en `ProductCatalog.skusByStockLevel()` de la sesión 3. Esta vez la lógica va en `ProductService`.

Antes de programar, prueba `GET /products/in-stock` con tu código actual y fíjate qué responde. Explica en un comentario del controller por qué pasa eso y por qué deja de pasar cuando agregas el endpoint.

---

## Parte 2 · El recurso `customers`

Construye el flujo completo, copiando el patrón de productos:

| Capa | Clase | Qué hace |
|---|---|---|
| Puerto | `application/port/CustomerRepository` | Interfaz con `findAll()` y `findById(String id)` |
| Adaptador | `infrastructure/persistence/InMemoryCustomerRepository` | `@Repository` con 4 clientes en un `LinkedHashMap` |
| Caso de uso | `application/CustomerService` | `@Service` que recibe el repositorio por constructor |
| DTO | `infrastructure/web/dto/CustomerResponse` | Record con `id`, `fullName`, `email`, `type` y `discountRate` |
| Controller | `infrastructure/web/CustomerController` | `GET /customers` y `GET /customers/{id}` (404 si no existe) |

Los 4 clientes iniciales:

| id | Nombre | Correo | Tipo |
|---|---|---|---|
| C-1 | María Rojas | maria@correo.com | VIP |
| C-2 | Juan Pérez | juan@correo.com | NEW |
| C-3 | Carla Díaz | carla@correo.com | VIP |
| C-4 | Luis Torres | luis@correo.com | FREQUENT |

`GET /customers/C-1` debe responder:

```json
{
  "id": "C-1",
  "fullName": "María Rojas",
  "email": "maria@correo.com",
  "type": "VIP",
  "discountRate": 0.10
}
```

> `discountRate` sale de `CustomerType.discountRate()`: no lo escribas a mano en el DTO.

---

## Parte 3 · Precio para un cliente

`GET /products/{sku}/price?customerId=C-1` devuelve el precio de un producto con el descuento que le toca al cliente según su tipo (NEW 0 %, FREQUENT 5 %, VIP 10 %).

```json
{
  "sku": "KB-001",
  "customerId": "C-1",
  "type": "VIP",
  "listPrice": 199.90,
  "discount": 19.99,
  "finalPrice": 179.91
}
```

| Petición | Respuesta |
|---|---|
| `GET /products/KB-001/price?customerId=C-1` | 200 · VIP: descuento 19.99, final 179.91 |
| `GET /products/KB-001/price?customerId=C-4` | 200 · FREQUENT: descuento 10.00, final 189.90 |
| `GET /products/MS-002/price?customerId=C-2` | 200 · NEW: descuento 0.00, final 79.90 |
| `GET /products/XX-999/price?customerId=C-1` | 404 · el producto no existe |
| `GET /products/KB-001/price?customerId=C-99` | 404 · el cliente no existe |

Construye:

| Clase | Qué hace |
|---|---|
| `application/PriceQuote` | Record con `product`, `customer`, `discount` y `finalPrice` |
| `application/PricingService` | `@Service` que recibe **los dos** repositorios por constructor y expone `Optional<PriceQuote> priceFor(String sku, String customerId)` |
| `infrastructure/web/dto/PriceResponse` | Record con el JSON de arriba |
| `infrastructure/web/PricingController` | `@GetMapping("/products/{sku}/price")` con `@PathVariable` y `@RequestParam` |

Reglas:

- **El cálculo se hace con `Money`**: `percentage()` y `subtract()`. Nada de `BigDecimal` suelto ni `double`.
- **El porcentaje sale de `CustomerType.discountRate()`**: no escribas 0.10 a mano.
- **Sin `if` para los 404**: si no existe el producto o el cliente, `priceFor` devuelve `Optional.empty()`. Encadena los dos `Optional` con `flatMap` y `map`.

> Pista: `productRepository.findBySku(sku).flatMap(product -> customerRepository.findById(customerId).map(customer -> ...))`

---

## Parte 4 · Pruebas

En `OrdersServiceApplicationTests` agrega una prueba por cada endpoint nuevo, siguiendo el estilo de las que ya existen:

- `GET /products?maxPrice=200` devuelve 2 productos.
- `GET /products/in-stock` devuelve 3.
- `GET /products/stock-levels` tiene `HS-004` en `OUT_OF_STOCK`.
- `GET /customers` devuelve 4.
- `GET /customers/C-1` es VIP.
- `GET /customers/C-99` responde 404.
- `GET /products/KB-001/price?customerId=C-1` devuelve `finalPrice` 179.91.
- El precio responde 404 si no existe el producto o el cliente.

`mvn clean verify` debe terminar en **BUILD SUCCESS**.

Agrega también las peticiones nuevas a `requests.http`.

---

## Responde en comentarios

1. En `CustomerService`, ¿por qué el constructor recibe un `CustomerRepository` (la interfaz) y no un `InMemoryCustomerRepository`?
2. ¿Qué pasaría si `ProductController` devolviera `List<Product>` en vez de `List<ProductResponse>`? Nombra una ventaja de usar el DTO.
3. En `PricingService`, ¿qué diferencia hay entre `map` y `flatMap` en un `Optional`? ¿Qué pasaría si usaras `map` en los dos pasos?
4. En `application.yml` cambia `orders.catalog.file` a `no-existe.csv` y arranca el servicio. ¿Qué pasa? ¿La excepción que ves es checked o unchecked, y por qué? ¿Por qué conviene que el servicio **no arranque** en vez de arrancar con el catálogo vacío? Vuelve a dejar `productos.csv`.

---

## Qué se revisa

- Cada clase está en su capa: el controller no tiene lógica, el servicio no conoce HTTP y el dominio no conoce Spring.
- Inyección por constructor y campos `final`, sin `@Autowired` en campos.
- Las consultas usan streams, sin bucles `for`.
- El precio se calcula con `Money` y sin `if` para los 404.
- `mvn clean verify` pasa con todas las pruebas.
- Commits claros, por ejemplo `feat(customers): agrega GET /customers`.

## Reto extra (opcional)

Agrega `GET /customers?type=VIP`, que filtre por tipo de cliente. Si el tipo no existe (`?type=GOLD`), ¿qué responde Spring? Explica por qué en un comentario.
