# 03 · CRUD de productos

[← 02 · REST](02-rest-verbos-y-codigos.md) · [README](../README.md) · Siguiente: [04 · DTOs y validación →](04-dtos-y-validacion.md)

---

## El puerto: `ProductRepository`

```java
public interface ProductRepository {
    List<Product> findAll();
    Optional<Product> findBySku(String sku);
    boolean existsBySku(String sku);
    void save(Product product);        // crea o reemplaza
    void deleteBySku(String sku);
}
```

`save` sirve para crear y para actualizar: si el SKU ya está, lo reemplaza. Es la misma idea que usará Spring Data JPA en la sesión 6.

## El adaptador: `InMemoryProductRepository`

Delega todo en `ProductCatalog`, que es un `Map<String, Product>` por SKU:

| Método del puerto | Qué llama |
|---|---|
| `findAll()` | `catalog.findAll()` |
| `findBySku(sku)` | `catalog.findBySku(sku)` |
| `existsBySku(sku)` | `catalog.findBySku(sku).isPresent()` |
| `save(product)` | `catalog.save(product)` → `products.put(sku, product)` |
| `deleteBySku(sku)` | `catalog.remove(sku)` |

Los cambios viven en memoria: al reiniciar, el catálogo vuelve a cargarse desde `productos.csv`.

## El servicio: `ProductService`

### `getBySku`

```java
public Product getBySku(String sku) {
    return productRepository.findBySku(sku)
            .orElseThrow(() -> new ProductNotFoundException(sku));
}
```

Lo reusan `update`, `delete` y el controller. Si el producto no existe, sale una excepción que termina en 404.

### `create`

```java
public Product create(String sku, String name, BigDecimal price, int stock) {
    if (productRepository.existsBySku(sku)) {
        throw new DuplicateSkuException(sku);
    }
    Product product = new Product(sku, name, Money.soles(price), stock);
    productRepository.save(product);
    return product;
}
```

- **El SKU único se revisa aquí**, no en `Product`: un producto no conoce a los demás; el servicio sí puede preguntarle al repositorio.
- El servicio recibe `BigDecimal` y lo convierte a `Money`. El dominio trabaja con `Money`; la web, con números.
- El constructor de `Product` **vuelve a validar** (nombre vacío, precio ≤ 0, stock negativo). Si algo pasara la validación de la web, el dominio lo frena igual con `IllegalArgumentException` → 400.

### `update`

```java
public Product update(String sku, String name, BigDecimal price, int stock) {
    getBySku(sku);                                         // 404 si no existe
    Product updated = new Product(sku, name, Money.soles(price), stock);
    productRepository.save(updated);
    return updated;
}
```

`Product` no tiene setters (así protege sus reglas). Para "actualizar", creamos uno nuevo con el **mismo SKU** y reemplazamos el anterior.

### `delete`

```java
public void delete(String sku) {
    getBySku(sku);                                         // 404 si no existe
    productRepository.deleteBySku(sku);
}
```

## El controller: `ProductController`

| Método | Anotación | Recibe | Devuelve |
|---|---|---|---|
| `findAll()` | `@GetMapping` | | `List<ProductResponse>` → 200 |
| `findBySku(sku)` | `@GetMapping("/{sku}")` | `@PathVariable` | `ProductResponse` → 200 |
| `create(request)` | `@PostMapping` | `@Valid @RequestBody CreateProductRequest` | `ResponseEntity` → 201 + `Location` |
| `update(sku, request)` | `@PutMapping("/{sku}")` | `@PathVariable` + `@Valid @RequestBody UpdateProductRequest` | `ProductResponse` → 200 |
| `delete(sku)` | `@DeleteMapping("/{sku}")` | `@PathVariable` | `ResponseEntity<Void>` → 204 |

Fíjate en lo que **no** tiene: ningún `if`, ningún `try/catch`, ningún `ResponseEntity.notFound()`. El controller traduce HTTP ↔ aplicación y nada más.

### `@RequestBody`

Le dice a Spring: "el body de la petición es un JSON; conviértelo a este record". Jackson hace la conversión usando los nombres de los componentes del record:

```json
{ "sku": "PD-005", "name": "Pad mouse XL", "price": 49.90, "stock": 20 }
```

```java
new CreateProductRequest("PD-005", "Pad mouse XL", new BigDecimal("49.90"), 20)
```

### ¿Por qué el SKU no va en `UpdateProductRequest`?

Porque ya viene en la URL (`PUT /products/KB-001`) y no se puede cambiar: es la identidad del producto. Si estuviera en los dos lugares, ¿cuál manda si no coinciden?

## Pruébalo

```http
### Crear → 201
POST http://localhost:8081/products
Content-Type: application/json

{ "sku": "PD-005", "name": "Pad mouse XL", "price": 49.90, "stock": 20 }

### Repetir → 409 Producto duplicado
### Actualizar → 200
PUT http://localhost:8081/products/MS-002
Content-Type: application/json

{ "name": "Mouse inalámbrico Pro", "price": 89.90, "stock": 10 }

### Eliminar → 204, y volver a pedirlo → 404
DELETE http://localhost:8081/products/HS-004
```
