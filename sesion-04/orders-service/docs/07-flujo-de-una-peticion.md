# 07 · Flujo de una petición

[← 06 · Infraestructura](06-infraestructura.md) · [README](../README.md) · Siguiente: [08 · Configuración →](08-configuracion.md)

Aquí juntamos todo: qué le pasa a una petición desde que sale del navegador hasta que vuelve el JSON.

---

## 1. `GET /products/MS-002` (el producto existe)

```mermaid
sequenceDiagram
    autonumber
    participant C as Cliente (navegador, IntelliJ, curl)
    participant T as Tomcat
    participant D as DispatcherServlet
    participant PC as ProductController
    participant PS as ProductService
    participant R as InMemoryProductRepository
    participant J as Jackson
    C->>T: GET http://localhost:8081/products/MS-002
    T->>D: entrega la petición
    D->>PC: findBySku("MS-002")
    PC->>PS: findBySku("MS-002")
    PS->>R: findBySku("MS-002")
    R-->>PS: Optional[Product MS-002]
    PS-->>PC: Optional[Product MS-002]
    PC->>PC: map(ProductResponse::from) y ResponseEntity.of(...)
    PC-->>D: 200 OK + ProductResponse
    D->>J: convierte ProductResponse a JSON
    J-->>C: 200 {"sku":"MS-002", ...}
```

| # | Quién | Qué pasa |
|---|---|---|
| 1 | Cliente | Envía `GET /products/MS-002` al puerto 8081 |
| 2 | **Tomcat** | El servidor web embebido recibe la conexión HTTP |
| 3 | **DispatcherServlet** | El "recepcionista" de Spring MVC: busca qué método atiende `GET /products/{sku}` y encuentra `ProductController.findBySku` |
| 3 | | Extrae `MS-002` de la URL y lo pasa como `@PathVariable sku` |
| 4–5 | Controller → Servicio → Repositorio | Cada capa delega en la siguiente |
| 6 | Repositorio | `ProductCatalog` busca en su `Map` y devuelve `Optional` con el producto |
| 8 | Controller | Convierte `Product` en `ProductResponse` y arma un `ResponseEntity` 200 |
| 10 | **Jackson** | Convierte el record a JSON |
| 11 | Cliente | Recibe `200 OK` con `Content-Type: application/json` |

Respuesta:

```http
HTTP/1.1 200
Content-Type: application/json

{"sku":"MS-002","name":"Mouse inalámbrico","price":79.90,"currency":"PEN","stock":3,"stockLevel":"LOW"}
```

---

## 2. `GET /products/XX-999` (no existe)

El camino es el mismo hasta el repositorio. Ahí cambia:

```mermaid
sequenceDiagram
    participant PC as ProductController
    participant PS as ProductService
    participant R as InMemoryProductRepository
    PC->>PS: findBySku("XX-999")
    PS->>R: findBySku("XX-999")
    R-->>PS: Optional.empty
    PS-->>PC: Optional.empty
    PC->>PC: map(...) sigue vacío → ResponseEntity.of(vacío)
    PC-->>PC: 404 Not Found, sin cuerpo
```

Nadie lanzó una excepción ni escribió un `if`: el `Optional` vacío viajó por las capas y `ResponseEntity.of` lo tradujo a **404**.

---

## 3. `GET /products` (la lista)

1. `DispatcherServlet` encuentra `ProductController.findAll()`.
2. El servicio pide `findAll()` al repositorio, que devuelve una **copia de solo lectura** (`List.copyOf`) de los 4 productos.
3. El controller convierte cada `Product` en `ProductResponse` con un stream.
4. Jackson devuelve un **arreglo JSON** `[ {...}, {...}, {...}, {...} ]` con 200 OK.

---

## 4. ¿Y si la ruta no existe?

`GET /productos` (en español) no coincide con ninguna ruta: Spring responde **404** con su propio JSON de error. Ninguna clase nuestra se ejecuta.

---

## 5. Pruébalo tú

Con el servicio corriendo:

| Petición | Esperado |
|---|---|
| `GET /products` | 200 · 4 productos |
| `GET /products/KB-001` | 200 · `stockLevel` = `AVAILABLE` |
| `GET /products/HS-004` | 200 · `stock` = 0, `stockLevel` = `OUT_OF_STOCK` |
| `GET /products/XX-999` | 404 |
| `GET /actuator/health` | 200 · `"status": "UP"` |

Usa `requests.http` en IntelliJ, el navegador o `curl -i http://localhost:8081/products/KB-001` (`-i` muestra el código de estado).

---

## Error común

> Pensar que `/products/in-stock` "no existe". Con el código actual, Spring la interpreta como `/products/{sku}` con `sku = "in-stock"` y responde 404 porque no hay un producto con ese SKU. Las rutas con variables atrapan cualquier texto en esa posición.

[← 06 · Infraestructura](06-infraestructura.md) · [README](../README.md) · Siguiente: [08 · Configuración →](08-configuracion.md)
