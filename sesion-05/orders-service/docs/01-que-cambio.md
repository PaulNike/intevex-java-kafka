# 01 · Qué cambió desde la sesión 4

[README](../README.md) · Siguiente: [02 · REST: verbos y códigos →](02-rest-verbos-y-codigos.md)

La sesión 5 parte del `orders-service` de la sesión 4 **más los clientes de la Tarea 4** (`CustomerRepository`, `InMemoryCustomerRepository`, `CustomerService`, `CustomerController`, `CustomerResponse`). Sobre eso agrega escritura, pedidos, validación y manejo de errores.

---

## Archivos nuevos

| Capa | Archivo | Para qué |
|---|---|---|
| domain | `exception/CustomerNotFoundException` | "No existe un cliente con id X" → 404 |
| domain | `exception/OrderNotFoundException` | "No existe un pedido con id X" → 404 |
| application | `port/OrderRepository` | Puerto para guardar y buscar pedidos |
| application | `OrderService` | Casos de uso: crear, consultar, confirmar, cancelar |
| application | `OrderLine` | Record `(sku, quantity)`: una línea del pedido, sin nada de la web |
| application | `OrderSummary` | Record `(order, subtotal, discount, total)`: el pedido con sus montos ya calculados |
| infrastructure | `config/DiscountConfig` | Registra `CustomerTypeDiscount` como bean con `@Bean` |
| infrastructure | `persistence/InMemoryOrderRepository` | Pedidos en un `ConcurrentHashMap` |
| infrastructure | `web/OrderController` | `POST /orders`, `GET /orders/{id}`, `confirm`, `cancel` |
| infrastructure | `web/GlobalExceptionHandler` | Traduce excepciones a `ProblemDetail` |
| infrastructure | `web/dto/CreateProductRequest`, `UpdateProductRequest` | Body de POST y PUT de productos, con validación |
| infrastructure | `web/dto/CreateOrderRequest`, `OrderItemRequest` | Body de `POST /orders`, con validación anidada |
| infrastructure | `web/dto/OrderResponse`, `OrderItemResponse` | JSON de un pedido |

## Archivos modificados

| Archivo | Cambio | Por qué |
|---|---|---|
| `catalog/ProductCatalog` | + `save(Product)` y `remove(String sku)` | El repositorio en memoria necesita escribir en el catálogo |
| `application/port/ProductRepository` | + `existsBySku`, `save`, `deleteBySku` | El puerto ahora también escribe |
| `persistence/InMemoryProductRepository` | Implementa los métodos nuevos | Delegando en `ProductCatalog` |
| `application/ProductService` | `findBySku` (Optional) → `getBySku` (lanza excepción) + `create`, `update`, `delete` | Ver abajo |
| `web/ProductController` | + POST, PUT, DELETE. `GET /{sku}` ya no usa `ResponseEntity.of` | El 404 lo arma el handler |
| `web/CustomerController` | `GET /{id}` usa `getById`, que lanza `CustomerNotFoundException` | Mismo patrón que productos |
| `OrdersServiceApplicationTests` | 5 pruebas → 13 | Cubren CRUD, pedidos y errores |
| `requests.http` | Todas las peticiones nuevas, también las que fallan | Para ver cada código HTTP |

## El cambio de idea más importante: de `Optional` a excepción

En la sesión 4:

```java
// ProductService
public Optional<Product> findBySku(String sku) { ... }

// ProductController
return ResponseEntity.of(productService.findBySku(sku).map(ProductResponse::from));
```

En la sesión 5:

```java
// ProductService
public Product getBySku(String sku) {
    return productRepository.findBySku(sku)
            .orElseThrow(() -> new ProductNotFoundException(sku));
}

// ProductController
return ProductResponse.from(productService.getBySku(sku));
```

¿Por qué? Porque ahora hay **muchos** casos donde algo puede no existir: actualizar, borrar, crear un pedido con un producto o un cliente que no existe, confirmar un pedido que no existe. Si cada método devolviera `Optional`, cada controller tendría que decidir el 404. Con excepciones, el servicio dice **qué** pasó y un solo lugar (`GlobalExceptionHandler`) decide **cómo** se responde.

> El **repositorio** sigue devolviendo `Optional`: para él, no encontrar algo es normal. Es el **servicio** el que sabe que, en ese caso de uso, el producto *tiene* que existir.

## Lo que NO cambió

- El paquete `domain` (salvo las dos excepciones nuevas). `Order`, `Product`, `Money` y `OrderStatus` son los mismos del Módulo 1: sus reglas ahora protegen la API.
- `pom.xml`: ya tenía `spring-boot-starter-validation` desde la sesión 4.
- `application.yml`: puerto 8081, catálogo, Actuator.
