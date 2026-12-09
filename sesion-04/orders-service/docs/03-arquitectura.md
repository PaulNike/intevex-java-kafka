# 03 · Arquitectura: hexagonal ligera

[← 02 · Arranque](02-arranque.md) · [README](../README.md) · Siguiente: [04 · Dominio →](04-dominio.md)

---

## 1. La idea en una frase

**El negocio en el centro; la tecnología (HTTP, archivos, bases de datos) en los bordes, enchufada por interfaces.**

Se llama *hexagonal* (o *puertos y adaptadores*) porque se dibuja como un hexágono: el dominio adentro y, alrededor, los "enchufes" por donde entra y sale la información.

```mermaid
flowchart LR
    subgraph INF[infrastructure · adaptadores]
        WEB[web/ProductController]
        MEM[persistence/InMemoryProductRepository]
    end
    subgraph APP[application · casos de uso]
        SVC[ProductService]
        PORT{{port/ProductRepository}}
    end
    subgraph DOM[domain · reglas del negocio]
        PROD[Product, Money, Order...]
    end
    HTTP((HTTP)) --> WEB
    WEB --> SVC
    SVC --> PORT
    SVC --> PROD
    MEM -. implementa .-> PORT
    MEM --> CSV[(productos.csv)]
```

---

## 2. Las tres capas

| Capa | Paquete | Qué contiene | Conoce a |
|---|---|---|---|
| **Dominio** | `domain` (+ `catalog`, `discount`, `payment`) | Las reglas del negocio: `Product`, `Money`, `Order`, excepciones | Nadie. Es Java puro |
| **Aplicación** | `application` | Los casos de uso (`ProductService`) y los **puertos**: interfaces de lo que la aplicación necesita (`ProductRepository`) | Al dominio |
| **Infraestructura** | `infrastructure` | Los **adaptadores**: la parte web (`ProductController`, DTOs) y la de datos (`InMemoryProductRepository`) | A la aplicación y al dominio |

> En nuestro proyecto, `catalog` (ProductCatalog y CatalogLoader) se quedó en su paquete original de la sesión 3 para no cambiar nada. Técnicamente es un detalle de almacenamiento: quien lo usa es el adaptador `InMemoryProductRepository`.

---

## 3. La regla de dependencias

**Las flechas solo apuntan hacia adentro.**

```
infrastructure  ──▶  application  ──▶  domain
```

- `domain` no importa nada de `application` ni de `infrastructure`, y **ninguna clase de Spring**.
- `application` no sabe si los productos vienen de un CSV, de PostgreSQL o de otro servicio.
- `infrastructure` es la única capa que conoce HTTP, JSON o archivos.

Compruébalo tú: abre cualquier archivo de `domain` y mira los `import`. No hay ni uno de `org.springframework`.

---

## 4. Puertos y adaptadores

- **Puerto**: una **interfaz** que dice *qué* necesita la aplicación. `ProductRepository` dice "necesito poder listar productos y buscar uno por SKU".
- **Adaptador**: una **clase** que dice *cómo* se hace. `InMemoryProductRepository` lo hace leyendo un CSV y guardando en un `Map`.

```java
// Puerto (application/port): QUÉ
public interface ProductRepository {
    List<Product> findAll();
    Optional<Product> findBySku(String sku);
}

// Adaptador (infrastructure/persistence): CÓMO
@Repository
public class InMemoryProductRepository implements ProductRepository { ... }
```

`ProductService` recibe un `ProductRepository`, **la interfaz**. Nunca menciona `InMemoryProductRepository`.

### ¿Por qué tanto trabajo?

Porque en la **sesión 6** vamos a guardar los productos en PostgreSQL. Ese día:

1. Creamos `JpaProductRepository implements ProductRepository`.
2. Dejamos de usar `InMemoryProductRepository`.
3. **`ProductService`, `ProductController` y el dominio no cambian ni una línea.**

Y en las pruebas podemos pasarle a `ProductService` un repositorio falso, sin base de datos y sin Spring.

---

## 5. ¿Y la arquitectura de capas clásica?

Es muy común ver `controller` / `service` / `repository`. La diferencia con lo nuestro:

| Capas clásicas | Hexagonal ligera |
|---|---|
| El servicio depende de la clase del repositorio, muchas veces de JPA | El servicio depende de una **interfaz** propia (el puerto) |
| Las entidades suelen tener anotaciones de base de datos | El dominio es Java puro: las anotaciones viven en la infraestructura |
| Cambiar de tecnología toca varias capas | Cambiar de tecnología es cambiar un adaptador |

Para un CRUD pequeño, las capas clásicas alcanzan. Para un sistema que va a crecer y dividirse en microservicios, como el nuestro, conviene la hexagonal.

---

## Error común

> Poner lógica de negocio en el controller ("si el stock es 0, devuelve...") o anotaciones de Spring en el dominio. Si el código responde a la pregunta *¿qué regla del negocio se cumple?*, va en `domain`. Si responde *¿cómo llega o sale la información?*, va en `infrastructure`.

[← 02 · Arranque](02-arranque.md) · [README](../README.md) · Siguiente: [04 · Dominio →](04-dominio.md)
