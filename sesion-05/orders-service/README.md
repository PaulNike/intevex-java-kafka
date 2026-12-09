# orders-service · API de pedidos

**Java y Microservicios con Kafka · Intevex Academy · Sesión 5 · Módulo 2: APIs REST con Spring Boot**

> Este es el servicio **como iría a producción**: solo dominio, aplicación e infraestructura. Las demos de clase están en `../orders-service-all`.

En la sesión 4 el servicio solo sabía **leer** productos. En la sesión 5 se convierte en una API REST completa: crea, actualiza y elimina productos, consulta clientes, **crea pedidos** con descuento, los confirma y los cancela. Además, **valida** lo que recibe con `@Valid` y responde **todos** los errores con el mismo formato (`ProblemDetail`, RFC 9457) desde un solo lugar: `GlobalExceptionHandler`.

El paquete `domain` sigue sin una sola línea de Spring.

---

## En 30 segundos

```bash
mvn clean verify       # compila y corre las 13 pruebas → BUILD SUCCESS
mvn spring-boot:run    # levanta el servicio en http://localhost:8081
```

Crea un pedido para María (cliente VIP):

```bash
curl -X POST http://localhost:8081/orders \
  -H "Content-Type: application/json" \
  -d '{ "customerId": "C-1", "items": [ { "sku": "KB-001", "quantity": 1 }, { "sku": "MS-002", "quantity": 2 } ] }'
```

```json
{
  "id": "3f9a1c2e",
  "customerId": "C-1",
  "customerName": "María Rojas",
  "status": "CREATED",
  "items": [
    { "sku": "KB-001", "name": "Teclado mecánico", "unitPrice": 199.90, "quantity": 1, "subtotal": 199.90 },
    { "sku": "MS-002", "name": "Mouse inalámbrico", "unitPrice": 79.90, "quantity": 2, "subtotal": 159.80 }
  ],
  "subtotal": 359.70,
  "discount": 35.97,
  "total": 323.73,
  "createdAt": "2026-12-12T00:15:30.123Z"
}
```

Y un error, pidiendo más mouses de los que hay:

```json
{
  "type": "about:blank",
  "title": "Stock insuficiente",
  "status": 409,
  "detail": "Stock insuficiente de Mouse inalámbrico: pediste 10, hay 3",
  "instance": "/orders",
  "sku": "MS-002",
  "requested": 10,
  "available": 3
}
```

Requisitos: **JDK 21**, **Maven 3.9+** e **IntelliJ IDEA** (para usar `requests.http`).

---

## Endpoints

### Productos

| Método | Ruta | Body | Respuesta |
|---|---|---|---|
| GET | `/products` | | 200 · todos |
| GET | `/products/{sku}` | | 200 · el producto · 404 |
| POST | `/products` | `CreateProductRequest` | **201** + `Location: /products/{sku}` · 400 · 409 si el SKU ya existe |
| PUT | `/products/{sku}` | `UpdateProductRequest` | 200 · 400 · 404 |
| DELETE | `/products/{sku}` | | **204** sin body · 404 |

### Clientes

| Método | Ruta | Respuesta |
|---|---|---|
| GET | `/customers` | 200 · los 4 clientes |
| GET | `/customers/{id}` | 200 · 404 |

### Pedidos

| Método | Ruta | Body | Respuesta |
|---|---|---|---|
| POST | `/orders` | `CreateOrderRequest` | **201** + `Location: /orders/{id}` · 400 · 404 (cliente o producto) · 409 (stock) |
| GET | `/orders/{id}` | | 200 · 404 |
| POST | `/orders/{id}/confirm` | | 200 · 404 · 409 si el estado no lo permite |
| POST | `/orders/{id}/cancel` | | 200 · 404 · 409 |

### Operación

| Método | Ruta | Respuesta |
|---|---|---|
| GET | `/actuator/health` | 200 · `{"status":"UP"}` |
| GET | `/actuator/info` | 200 · nombre, descripción y versión |

Pruébalos desde IntelliJ con `requests.http`: el archivo crea un pedido, guarda su `id` y lo usa en las peticiones siguientes.

---

## Datos iniciales

| SKU | Producto | Precio | Stock |
|---|---|---|---|
| KB-001 | Teclado mecánico | 199.90 | 15 |
| MS-002 | Mouse inalámbrico | 79.90 | 3 |
| MN-003 | Monitor 27" | 1099.00 | 5 |
| HS-004 | Audífonos gamer | 249.50 | 0 |

| id | Cliente | Tipo | Descuento |
|---|---|---|---|
| C-1 | María Rojas | VIP | 10 % |
| C-2 | Juan Pérez | NEW | 0 % |
| C-3 | Carla Díaz | VIP | 10 % |
| C-4 | Luis Torres | FREQUENT | 5 % |

Todo vive **en memoria**: al reiniciar, los productos vuelven al CSV y los pedidos desaparecen. En la sesión 6 pasan a PostgreSQL con JPA.

---

## Mapa del código

```
orders-service/
├── pom.xml
├── requests.http                               peticiones de prueba (CRUD + pedidos + errores)
├── docs/                                       ← esta guía
└── src/main/java/pe/intevex/orders/
    ├── OrdersServiceApplication
    ├── domain/                                 Java puro (sin cambios, salvo 2 excepciones nuevas)
    │   └── exception/ CustomerNotFound, OrderNotFound  ← nuevas
    ├── catalog/ProductCatalog                  + save() y remove()
    ├── discount/, payment/                     del Módulo 1
    ├── application/
    │   ├── ProductService                      CRUD (guía 03)
    │   ├── CustomerService
    │   ├── OrderService, OrderLine, OrderSummary   pedidos (guía 06)
    │   └── port/ ProductRepository, CustomerRepository, OrderRepository
    └── infrastructure/
        ├── config/DiscountConfig               @Configuration + @Bean (guía 06)
        ├── persistence/ InMemoryProduct/Customer/OrderRepository
        └── web/
            ├── ProductController, CustomerController, OrderController
            ├── GlobalExceptionHandler          errores → ProblemDetail (guía 05)
            └── dto/                            requests con validación + responses (guía 04)
```

```mermaid
flowchart LR
    C[Cliente HTTP] --> OC[OrderController]
    OC -- "@Valid CreateOrderRequest" --> OS[OrderService]
    OS --> OR{{OrderRepository}}
    OS --> CR{{CustomerRepository}}
    OS --> PR{{ProductRepository}}
    OS --> DP{{DiscountPolicy<br/>@Bean}}
    OS --> O[domain: Order]
    O -. lanza excepción .-> GEH[GlobalExceptionHandler]
    GEH -- ProblemDetail --> C
```

---

## Guía detallada

| # | Guía | Qué vas a entender |
|---|---|---|
| 01 | [Qué cambió desde la sesión 4](docs/01-que-cambio.md) | Cada archivo nuevo o modificado y por qué |
| 02 | [REST: verbos y códigos](docs/02-rest-verbos-y-codigos.md) | GET, POST, PUT, DELETE, 200/201/204/400/404/409, `Location`, idempotencia |
| 03 | [CRUD de productos](docs/03-crud-productos.md) | `ProductService` y `ProductController` método por método |
| 04 | [DTOs y validación](docs/04-dtos-y-validacion.md) | Requests vs responses, Bean Validation, `@Valid`, listas anidadas |
| 05 | [Manejo de errores](docs/05-manejo-de-errores.md) | Excepciones del dominio, `@RestControllerAdvice`, `ProblemDetail` |
| 06 | [Pedidos](docs/06-pedidos.md) | `OrderService`, `@Bean` para `DiscountPolicy`, estados, `ConcurrentHashMap` |
| 07 | [Flujo de una petición](docs/07-flujo-de-una-peticion.md) | `POST /orders` cuando sale bien y cuando falla |
| 08 | [Pruebas](docs/08-pruebas.md) | Las 13 pruebas con MockMvc y `@DirtiesContext` |
| 09 | [Glosario](docs/09-glosario.md) | Todos los términos de la sesión |
| 10 | [Autoevaluación](docs/10-autoevaluacion.md) | Preguntas con respuesta para repasar |

Lo que ya se explicó en la sesión 4 (arquetipo, `pom.xml`, arranque, IoC, perfiles, Actuator) no se repite: está en `sesion-04/orders-service/docs`.

---

## Lo que este servicio todavía no hace (y cuándo llega)

| Pendiente | Sesión |
|---|---|
| Guardar en base de datos (PostgreSQL + JPA + Flyway) | 6 |
| Pruebas por capa (Mockito, `@WebMvcTest`, Testcontainers) y Swagger UI | 7 |
| Descontar el stock: lo hará `inventory-service`, el único dueño del stock | 8 |
| Pagar pedidos llamando a `payments-service` | 9 |
| Publicar el evento `OrderCreated` en Kafka | 12 |
