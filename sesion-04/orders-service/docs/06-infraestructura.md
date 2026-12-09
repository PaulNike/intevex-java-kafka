# 06 · Infraestructura: adaptadores

[← 05 · Aplicación](05-aplicacion.md) · [README](../README.md) · Siguiente: [07 · Flujo de una petición →](07-flujo-de-una-peticion.md)

La infraestructura tiene dos adaptadores: uno de **salida** (de dónde salen los datos) y uno de **entrada** (cómo llegan las peticiones).

---

## 1. Adaptador de persistencia: `InMemoryProductRepository`

```java
package pe.intevex.orders.infrastructure.persistence;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;
import pe.intevex.orders.application.port.ProductRepository;
import pe.intevex.orders.catalog.CatalogLoader;
import pe.intevex.orders.catalog.ProductCatalog;
import pe.intevex.orders.domain.Product;

import java.util.List;
import java.util.Optional;

@Repository
public class InMemoryProductRepository implements ProductRepository {

    private final ProductCatalog catalog;

    public InMemoryProductRepository(@Value("${orders.catalog.file}") String catalogFile) {
        this.catalog = CatalogLoader.fromResource(catalogFile);
    }

    @Override
    public List<Product> findAll() {
        return catalog.findAll();
    }

    @Override
    public Optional<Product> findBySku(String sku) {
        return catalog.findBySku(sku);
    }
}
```

| Pieza | Qué hace |
|---|---|
| `@Repository` | Igual que `@Service`, crea un bean. El nombre indica que es **acceso a datos** |
| `implements ProductRepository` | Cumple el contrato del puerto. Por eso Spring lo inyecta donde se pide un `ProductRepository` |
| `@Value("${orders.catalog.file}")` | Inyecta el **valor** de una propiedad de `application.yml`. Aquí llega el texto `"productos.csv"` (guía 08) |
| `CatalogLoader.fromResource(...)` | Lo mismo de la sesión 3: lee el CSV y arma un `ProductCatalog` |
| `@Override` | El método implementa uno de la interfaz. Si te equivocas en el nombre, no compila |

**Reutilización:** este adaptador no reinventa nada. Envuelve `ProductCatalog` y `CatalogLoader`, que ya sabían cargar y buscar, y los "enchufa" al puerto.

**Cuándo se carga el CSV:** una sola vez, al arrancar, porque el bean es singleton y el constructor se ejecuta una vez. Si el archivo no existe, `CatalogLoader` lanza `CatalogLoadException` y **la aplicación no arranca**. Es mejor fallar al inicio que arrancar con un catálogo vacío.

---

## 2. Adaptador web: `ProductController`

```java
package pe.intevex.orders.infrastructure.web;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pe.intevex.orders.application.ProductService;
import pe.intevex.orders.infrastructure.web.dto.ProductResponse;

import java.util.List;

@RestController
@RequestMapping("/products")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping
    public List<ProductResponse> findAll() {
        return productService.findAll().stream()
                .map(ProductResponse::from)
                .toList();
    }

    @GetMapping("/{sku}")
    public ResponseEntity<ProductResponse> findBySku(@PathVariable String sku) {
        return ResponseEntity.of(productService.findBySku(sku).map(ProductResponse::from));
    }
}
```

### Las anotaciones

| Anotación | Qué hace |
|---|---|
| `@RestController` | Crea un bean que **atiende peticiones HTTP**. Lo que devuelven sus métodos se convierte automáticamente a **JSON** |
| `@RequestMapping("/products")` | Prefijo de todas las rutas de esta clase |
| `@GetMapping` | Este método atiende `GET /products` |
| `@GetMapping("/{sku}")` | Atiende `GET /products/{sku}`. `{sku}` es una **variable de ruta** |
| `@PathVariable String sku` | Toma el valor de `{sku}` de la URL y lo pasa como parámetro: en `/products/MS-002`, `sku` vale `"MS-002"` |

### `findAll()`, línea por línea

```java
return productService.findAll().stream()   // List<Product> → Stream<Product>
        .map(ProductResponse::from)        // cada Product → ProductResponse
        .toList();                         // → List<ProductResponse>
```

Streams de la sesión 3. `ProductResponse::from` es una **referencia a método**: equivale a `p -> ProductResponse.from(p)`.

Spring toma la `List<ProductResponse>` devuelta, la convierte a un arreglo JSON con Jackson y responde **200 OK**.

### `findBySku()` y `ResponseEntity`

```java
return ResponseEntity.of(productService.findBySku(sku).map(ProductResponse::from));
```

1. `productService.findBySku(sku)` devuelve `Optional<Product>`.
2. `.map(ProductResponse::from)` lo convierte en `Optional<ProductResponse>`. Si está vacío, sigue vacío.
3. `ResponseEntity.of(optional)`:
   - con valor → **200 OK** y el producto en el cuerpo,
   - vacío → **404 Not Found** sin cuerpo.

**`ResponseEntity`** representa la respuesta HTTP completa: código de estado, cabeceras y cuerpo. Lo usamos cuando el código **no siempre** es 200. En la sesión 5 lo reemplazamos por un manejador global de errores.

### El controller no tiene lógica

Recibe, delega en el servicio, convierte a DTO y responde. Ni un `if` de negocio. Si mañana la API también tuviera una versión GraphQL, se agregaría otro adaptador de entrada y el servicio no cambiaría.

---

## 3. El DTO: `ProductResponse`

```java
package pe.intevex.orders.infrastructure.web.dto;

import pe.intevex.orders.domain.Product;
import pe.intevex.orders.domain.StockLevel;

import java.math.BigDecimal;

public record ProductResponse(
        String sku,
        String name,
        BigDecimal price,
        String currency,
        int stock,
        StockLevel stockLevel) {

    public static ProductResponse from(Product product) {
        return new ProductResponse(
                product.getSku(),
                product.getName(),
                product.getPrice().amount(),
                product.getPrice().currency(),
                product.getStock(),
                StockLevel.of(product.getStock()));
    }
}
```

Un **DTO** (*Data Transfer Object*) es un objeto que solo sirve para **transportar datos** hacia o desde fuera del servicio. Es un **record** (sesión 2): inmutable y sin lógica.

### ¿Por qué no devolver `Product` directamente?

| Sin DTO | Con DTO |
|---|---|
| El JSON cambia cada vez que cambias el dominio | El JSON es un **contrato** estable con quien consume la API |
| Expones todo lo que tenga la entidad | Eliges qué mostrar |
| `price` saldría como objeto `{"amount":..,"currency":..}` | Lo aplanas: `price` y `currency` por separado |
| No puedes agregar datos calculados | Agregas `stockLevel` sin tocar `Product` |

### `from(Product)`

Un **método de fábrica** (sesión 2) que sabe convertir una entidad del dominio en su DTO. Así la conversión está en un solo lugar.

### Cómo se ve en JSON

Jackson usa los **componentes del record** como nombres de campo:

```json
{
  "sku": "MN-003",
  "name": "Monitor 27\"",
  "price": 1099.00,
  "currency": "PEN",
  "stock": 5,
  "stockLevel": "LOW"
}
```

- `BigDecimal` sale como número con sus decimales.
- Un **enum** (`StockLevel`) sale como texto con su nombre.

---

## Error común

> Devolver `Product` desde el controller "porque es más rápido". Funciona, pero en cuanto agregues un campo interno al dominio aparecerá en la API sin que lo decidas, y cualquier cambio de nombre romperá a quien la consume.

[← 05 · Aplicación](05-aplicacion.md) · [README](../README.md) · Siguiente: [07 · Flujo de una petición →](07-flujo-de-una-peticion.md)
