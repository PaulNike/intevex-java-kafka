# 05 · Aplicación: casos de uso e inyección de dependencias

[← 04 · Dominio](04-dominio.md) · [README](../README.md) · Siguiente: [06 · Infraestructura →](06-infraestructura.md)

---

## 1. El puerto: `ProductRepository`

```java
package pe.intevex.orders.application.port;

import pe.intevex.orders.domain.Product;

import java.util.List;
import java.util.Optional;

public interface ProductRepository {

    List<Product> findAll();

    Optional<Product> findBySku(String sku);
}
```

| Línea | Qué significa |
|---|---|
| `public interface ProductRepository` | Una **interfaz**: un contrato sin implementación. Dice *qué* se puede hacer, no *cómo* |
| `List<Product> findAll()` | Devuelve todos los productos |
| `Optional<Product> findBySku(String sku)` | Puede no existir: lo decimos en el tipo de retorno, sin devolver `null` (sesión 3) |

Vive en `application/port` porque es **la aplicación** la que define lo que necesita. La infraestructura se adapta a ella, no al revés.

---

## 2. El caso de uso: `ProductService`

```java
package pe.intevex.orders.application;

import org.springframework.stereotype.Service;
import pe.intevex.orders.application.port.ProductRepository;
import pe.intevex.orders.domain.Product;

import java.util.List;
import java.util.Optional;

@Service
public class ProductService {

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public List<Product> findAll() {
        return productRepository.findAll();
    }

    public Optional<Product> findBySku(String sku) {
        return productRepository.findBySku(sku);
    }
}
```

### `@Service`

Le dice a Spring: **"crea un objeto de esta clase y adminístralo tú"**. A ese objeto administrado se le llama **bean**.

- Spring lo encuentra gracias al escaneo de `@SpringBootApplication` (guía 02).
- Crea **una sola instancia** para toda la aplicación (**singleton**). Mil peticiones usan el mismo `ProductService`.
- Por eso un `@Service` **no debe guardar datos de una petición en sus campos**: los compartirían todas.

### Inyección de dependencias por constructor

```java
private final ProductRepository productRepository;

public ProductService(ProductRepository productRepository) {
    this.productRepository = productRepository;
}
```

`ProductService` **necesita** un repositorio, pero no lo crea con `new`: lo **recibe** en el constructor. Spring ve el parámetro, busca un bean que sea un `ProductRepository` (encuentra `InMemoryProductRepository`) y se lo pasa. Eso es la **inyección de dependencias**.

**Inversión de control (IoC):** en `orders-domain`, `Main` creaba todo con `new` y decidía el orden. Aquí el control **se invierte**: Spring crea los objetos y los conecta; nosotros solo declaramos qué necesita cada uno.

| Sin Spring (sesión 3) | Con Spring (sesión 4) |
|---|---|
| `var catalog = CatalogLoader.fromResource("productos.csv");` | Spring crea `InMemoryProductRepository` |
| `var service = new ProductService(catalog);` | Spring crea `ProductService` y le pasa el repositorio |
| Tú controlas el orden | Spring resuelve el orden según las dependencias |

### ¿Y el `@Autowired`?

Verás mucho código con `@Autowired` sobre un campo. Con **un solo constructor**, Spring lo usa automáticamente: **no hace falta `@Autowired`**. Preferimos la inyección por constructor porque:

1. El campo puede ser **`final`**: nadie lo cambia después.
2. Se ve a simple vista qué necesita la clase.
3. En una prueba puedes hacer `new ProductService(repositorioFalso)` sin levantar Spring.

### ¿Por qué el servicio solo "pasa" la llamada?

Hoy `ProductService` delega todo en el repositorio. Parece una capa de más, pero es el lugar donde van a vivir los casos de uso: en la sesión 5 aquí estará "crear un pedido" (buscar productos, validar stock, crear `Order`, guardarlo). El controller sigue sin lógica y el dominio sigue sin saber de Spring.

---

## Error común

> **"Parameter 0 of constructor in ProductService required a bean of type 'ProductRepository' that could not be found."**: no hay ninguna clase con `@Repository` (o `@Component`) que implemente `ProductRepository`, o está fuera del paquete `pe.intevex.orders`. Si hubiera **dos**, el error sería "expected single matching bean but found 2".

[← 04 · Dominio](04-dominio.md) · [README](../README.md) · Siguiente: [06 · Infraestructura →](06-infraestructura.md)
