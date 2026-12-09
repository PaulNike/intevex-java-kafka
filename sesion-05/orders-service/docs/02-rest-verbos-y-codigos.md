# 02 · REST: verbos y códigos

[← 01 · Qué cambió](01-que-cambio.md) · [README](../README.md) · Siguiente: [03 · CRUD de productos →](03-crud-productos.md)

---

## Recursos y URLs

En REST, la URL nombra **una cosa** (un recurso) y el verbo HTTP dice **qué hacer** con ella.

| URL | Recurso |
|---|---|
| `/products` | La colección de productos |
| `/products/KB-001` | Un producto concreto |
| `/orders/3f9a1c2e` | Un pedido concreto |

Las URLs llevan **sustantivos en plural**, no verbos: `/products`, no `/getProducts` ni `/createProduct`.

## Los verbos que usamos

| Verbo | Qué hace | Ejemplo | ¿Lleva body? | ¿Idempotente? |
|---|---|---|---|---|
| GET | Lee | `GET /products/KB-001` | No | Sí |
| POST | Crea (o ejecuta una acción) | `POST /products`, `POST /orders/{id}/confirm` | Sí (a veces no) | **No** |
| PUT | Reemplaza el recurso completo | `PUT /products/KB-001` | Sí | Sí |
| DELETE | Elimina | `DELETE /products/KB-001` | No | Sí |
| PATCH | Cambia una parte | (lo usas en la Tarea 5) | Sí | Depende |

**Idempotente** significa que hacer la misma petición una vez o diez veces deja el sistema igual. `PUT /products/KB-001` con el mismo body diez veces deja el mismo producto. `POST /orders` diez veces crea **diez pedidos**. Por eso, si la red falla, reintentar un GET, PUT o DELETE es seguro y reintentar un POST no.

## Acciones que no son CRUD

Confirmar o cancelar un pedido no es "crear" ni "reemplazar": es una **acción** que cambia su estado según reglas. La convención que usamos es `POST` a una sub-ruta con el nombre de la acción:

```
POST /orders/{id}/confirm
POST /orders/{id}/cancel
```

¿Por qué no `PUT /orders/{id}` con `{"status": "CONFIRMED"}`? Porque así el cliente podría mandar cualquier estado y saltarse las reglas. Con una acción, la regla vive en `Order.confirm()` y el cliente solo puede pedir lo que el dominio permite.

## Códigos de estado

| Código | Nombre | Cuándo lo usamos |
|---|---|---|
| **200** | OK | GET, PUT y acciones que devuelven el recurso |
| **201** | Created | POST que crea algo. Va con el header `Location` |
| **204** | No Content | DELETE que salió bien: no hay nada que devolver |
| **400** | Bad Request | Los datos que mandó el cliente están mal: validación, JSON roto, cantidad 0 |
| **404** | Not Found | El recurso (o uno que se necesita, como el cliente de un pedido) no existe |
| **409** | Conflict | La petición está bien, pero choca con el estado actual: SKU repetido, sin stock, transición de estado no permitida |
| **500** | Internal Server Error | Un error que no esperábamos. Si aparece, falta manejarlo |

### 400 vs 409: la pregunta que siempre aparece

- **400**: si repites la petición *igual*, **siempre** fallará. El problema está en lo que mandaste (`"quantity": 0`).
- **409**: la petición es correcta, pero **ahora** no se puede. Si el estado cambia (llega stock, el SKU se libera), la misma petición funcionaría.

### `Location` en el 201

Cuando creamos algo, le decimos al cliente **dónde** quedó:

```http
HTTP/1.1 201
Location: /products/PD-005
Content-Type: application/json

{ "sku": "PD-005", "name": "Pad mouse XL", ... }
```

En el código:

```java
return ResponseEntity
        .created(URI.create("/products/" + product.getSku()))
        .body(ProductResponse.from(product));
```

### `ResponseEntity` o devolver el objeto directo

| Escribes | Spring responde |
|---|---|
| `public ProductResponse findBySku(...)` | 200 con el JSON |
| `ResponseEntity.created(uri).body(x)` | 201 + `Location` + JSON |
| `ResponseEntity.noContent().build()` | 204 sin body |

Usamos `ResponseEntity` **solo** cuando necesitamos un código distinto de 200 o un header. En el resto de casos devolvemos el DTO y el código queda limpio.
