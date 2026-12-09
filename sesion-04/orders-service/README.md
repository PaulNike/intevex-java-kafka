# orders-service · API de pedidos

**Java y Microservicios con Kafka · Intevex Academy · Sesión 4 · Módulo 2: APIs REST con Spring Boot**

> Este es el servicio **como iría a producción**: solo dominio, aplicación e infraestructura. Las demos de clase están en `../orders-service-all`.

El dominio que construimos en el Módulo 1 (`orders-domain`) ahora vive dentro de una aplicación **Spring Boot** y responde por HTTP con JSON. El paquete `domain` se copió **tal cual**, sin una sola línea de Spring: el negocio no depende del framework.

---

## En 30 segundos

```bash
mvn clean verify       # compila y corre las pruebas → BUILD SUCCESS
mvn spring-boot:run    # levanta el servicio en http://localhost:8081
```

```bash
curl http://localhost:8081/products/MS-002
```

```json
{ "sku": "MS-002", "name": "Mouse inalámbrico", "price": 79.90,
  "currency": "PEN", "stock": 3, "stockLevel": "LOW" }
```

Requisitos: **JDK 21**, **Maven 3.9+** e **IntelliJ IDEA** (para usar `requests.http`).

---

## Endpoints

| Método | Ruta | Respuesta |
|---|---|---|
| GET | `/products` | 200 · todos los productos |
| GET | `/products/{sku}` | 200 · el producto · 404 si no existe |
| GET | `/actuator/health` | 200 · `{"status":"UP", ...}` |
| GET | `/actuator/info` | 200 · nombre, descripción y versión |

Pruébalos desde IntelliJ abriendo `requests.http` y haciendo clic en ▶ junto a cada petición.

---

## Mapa del código

```
orders-service/
├── pom.xml                                   cómo se construye el proyecto (guía 01)
├── requests.http                             peticiones de prueba para IntelliJ
├── docs/                                     ← esta guía
└── src/
    ├── main/
    │   ├── java/pe/intevex/orders/
    │   │   ├── OrdersServiceApplication      arranque (guía 02)
    │   │   ├── domain/                       reglas del negocio · Java puro (guía 04)
    │   │   ├── catalog/                      catálogo en memoria y carga del CSV (guía 06)
    │   │   ├── discount/, payment/           del Módulo 1, se usan desde la sesión 5
    │   │   ├── application/                  casos de uso (guía 05)
    │   │   │   ├── ProductService
    │   │   │   └── port/ProductRepository
    │   │   └── infrastructure/               adaptadores (guía 06)
    │   │       ├── persistence/InMemoryProductRepository
    │   │       └── web/ProductController, dto/ProductResponse
    │   └── resources/
    │       ├── application.yml               configuración (guía 08)
    │       ├── application-dev.yml           perfil de desarrollo
    │       └── productos.csv                 catálogo inicial
    └── test/java/pe/intevex/orders/
        └── OrdersServiceApplicationTests     pruebas (guía 09)
```

```mermaid
flowchart LR
    C[Cliente HTTP] --> PC[ProductController]
    PC --> PS[ProductService]
    PS --> PR{{ProductRepository<br/>interfaz}}
    IM[InMemoryProductRepository] -. implementa .-> PR
    IM --> CSV[(productos.csv)]
    PS --> D[domain: Product, Money...]
```

---

## Guía de estudio

Léela en este orden. Cada guía explica el código **completo** de su tema, bloque por bloque, y cada palabra nueva queda en el glosario.

| # | Guía | Qué aprendes |
|---|---|---|
| 01 | [Arquetipo y `pom.xml`](docs/01-arquetipo.md) | Cómo nace el proyecto en Spring Initializr y qué hace cada línea del `pom.xml` |
| 02 | [Arranque](docs/02-arranque.md) | Qué pasa desde que ejecutas `mvn spring-boot:run` hasta que el servicio responde |
| 03 | [Arquitectura](docs/03-arquitectura.md) | Hexagonal ligera: capas, puertos, adaptadores y la regla de dependencias |
| 04 | [Dominio](docs/04-dominio.md) | Las clases del negocio y por qué no tienen nada de Spring |
| 05 | [Aplicación](docs/05-aplicacion.md) | `ProductService`, `ProductRepository`, beans e inyección de dependencias |
| 06 | [Infraestructura](docs/06-infraestructura.md) | El repositorio en memoria, el controller y el DTO |
| 07 | [Flujo de una petición](docs/07-flujo-de-una-peticion.md) | El recorrido completo de `GET /products/MS-002`, del navegador al JSON |
| 08 | [Configuración](docs/08-configuracion.md) | `application.yml`, `@Value`, perfiles y Actuator |
| 09 | [Pruebas](docs/09-pruebas.md) | `@SpringBootTest`, MockMvc y cómo leer una prueba que falla |
| 10 | [Glosario](docs/10-glosario.md) | Cada anotación, clase y concepto nuevo, y dónde aparece |
| 11 | [Autoevaluación](docs/11-autoevaluacion.md) | Preguntas para comprobar que entendiste |

---

## Qué cambió respecto de la sesión 3

| Antes · `orders-domain` | Ahora · `orders-service` |
|---|---|
| `Main` crea todo con `new` | Spring crea los objetos (beans) y los conecta |
| Se ejecuta y termina | Queda escuchando peticiones HTTP en el puerto 8081 |
| Salida por consola | Respuestas JSON |
| Valores escritos en el código | `application.yml` y perfiles |
| `Main`, retos y tarea en el mismo proyecto | Solo el servicio. Las prácticas van en `orders-service-all` |

## Próxima sesión

Sesión 5: crear y modificar productos, crear y confirmar pedidos, DTOs de entrada con `@Valid` y un manejador global de errores (`@RestControllerAdvice`) que convierte `ProductNotFoundException` en **404** e `InsufficientStockException` en **409**.
