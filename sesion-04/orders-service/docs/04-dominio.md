# 04 · Dominio

[← 03 · Arquitectura](03-arquitectura.md) · [README](../README.md) · Siguiente: [05 · Aplicación →](05-aplicacion.md)

El dominio es **el mismo de la sesión 3**, copiado sin cambios. Aquí tienes una ficha de cada pieza para ubicarla rápido. El detalle de cada una está en el material del Módulo 1 (`sesion-01` a `sesion-03`).

> **Ninguna clase de este paquete tiene anotaciones de Spring.** Podrías llevar `domain` a otro framework (Quarkus, Micronaut) o a una aplicación de consola y funcionaría igual.

---

## `domain/`

| Clase | Tipo | Qué representa | Regla que protege | Se vio en |
|---|---|---|---|---|
| `Product` | Clase (entidad) | Un producto del catálogo | SKU y nombre obligatorios, precio > 0, stock ≥ 0. Igualdad por SKU | Sesiones 1, 2 y 3 |
| `Customer` | Clase (entidad) | Un cliente | id, nombre y tipo obligatorios. Igualdad por id | Sesión 1 |
| `CustomerType` | Enum | NEW, FREQUENT, VIP | `discountRate()`: 0 %, 5 %, 10 % | Sesiones 1 y 2 |
| `Money` | Record (value object) | Un monto y su moneda | Siempre 2 decimales `HALF_UP`. No se mezclan monedas. Inmutable | Sesión 2 |
| `OrderItem` | Record | Una línea del pedido | Congela el precio al momento de comprar | Sesión 2 |
| `OrderStatus` | Enum | CREATED, CONFIRMED, PAID, CANCELLED | `canTransitionTo()`: qué cambios de estado se permiten | Sesión 2 |
| `Order` | Clase (entidad) | Un pedido | Solo se modifica en CREATED, no se confirma vacío, controla el stock | Sesiones 2 y 3 |
| `StockLevel` | Enum | OUT_OF_STOCK, LOW, AVAILABLE | `of(stock)`: 0 = agotado, ≤ 5 = bajo | Sesión 3 |

### `domain/exception/`

| Clase | Cuándo se lanza | En la sesión 5 será |
|---|---|---|
| `DomainException` | Abstracta: base de todos los errores del negocio | — |
| `ProductNotFoundException` | Se busca un SKU que no existe | HTTP 404 |
| `InsufficientStockException` | Se piden más unidades de las que hay | HTTP 409 |
| `InvalidOrderStateException` | Una operación no permitida en el estado actual del pedido | HTTP 409 |
| `InvalidQuantityException` | Cantidad ≤ 0 | HTTP 400 |
| `DuplicateSkuException` | Se agrega un SKU que ya existe | HTTP 409 |

## `catalog/`

| Clase | Qué hace |
|---|---|
| `ProductCatalog` | Catálogo en memoria con un `LinkedHashMap<String, Product>`: búsqueda por SKU con `Optional` y consultas con streams |
| `CatalogLoader` | Lee `productos.csv` (formato `sku;nombre;precio;stock`) y arma el catálogo. Traduce la `IOException` (checked) a `CatalogLoadException` (unchecked) |
| `CatalogLoadException` | Error **técnico** al cargar el archivo. No extiende `DomainException`: no es una regla del negocio rota |

## `discount/` y `payment/`

Políticas de descuento (`DiscountPolicy` y sus implementaciones) y medios de pago (`PaymentMethod`, sealed). **Hoy ningún endpoint los usa**: entran en juego en la sesión 5, cuando la API cree pedidos.

---

## ¿Qué usa hoy la API del dominio?

| Pieza | Dónde se usa |
|---|---|
| `Product` | Lo devuelve el repositorio y lo convierte el DTO |
| `Money` | `ProductResponse` lee `price.amount()` y `price.currency()` |
| `StockLevel` | `ProductResponse` calcula el nivel de stock |
| `ProductCatalog`, `CatalogLoader` | Los usa `InMemoryProductRepository` para cargar y buscar |

[← 03 · Arquitectura](03-arquitectura.md) · [README](../README.md) · Siguiente: [05 · Aplicación →](05-aplicacion.md)
