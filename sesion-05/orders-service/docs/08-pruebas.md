# 08 · Pruebas

[← 07 · Flujo](07-flujo-de-una-peticion.md) · [README](../README.md) · Siguiente: [09 · Glosario →](09-glosario.md)

```bash
mvn clean verify
```

---

## La configuración

```java
@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
class OrdersServiceApplicationTests {

    @Autowired
    private MockMvc mockMvc;
```

| Anotación | Qué hace |
|---|---|
| `@SpringBootTest` | Levanta la aplicación completa, con todos los beans |
| `@AutoConfigureMockMvc` | Crea un `MockMvc`: un cliente HTTP falso que llama a los controllers sin abrir un puerto |
| `@DirtiesContext(BEFORE_EACH_TEST_METHOD)` | Antes de **cada** prueba, Spring descarta el contexto y crea uno nuevo |

### ¿Por qué `@DirtiesContext`?

Los datos viven en memoria, dentro de beans singleton. Si una prueba borra `HS-004` y otra cuenta los productos esperando 4, el resultado depende del orden en que JUnit las ejecute. Con un contexto nuevo por prueba, cada una empieza con el catálogo del CSV y sin pedidos.

El costo: la suite tarda más (levanta Spring 13 veces). En la sesión 6, con base de datos, lo cambiamos por `@Transactional` en las pruebas, y en la sesión 7 separamos pruebas por capa.

## Las 13 pruebas

| Prueba | Petición | Espera |
|---|---|---|
| `listaLosCuatroProductosDelCatalogo` | `GET /products` | 200, 4 elementos |
| `productoInexistenteRespondeProblemDetail404` | `GET /products/XX-999` | 404, `title`, `detail` e `instance` |
| `creaUnProducto` | `POST /products` PD-005 | 201, `Location: /products/PD-005` |
| `rechazaUnProductoConDatosInvalidos` | `POST /products` con nombre vacío y precio 0 | 400, 2 errores |
| `rechazaUnSkuRepetido` | `POST /products` KB-001 | 409 |
| `actualizaUnProducto` | `PUT /products/MS-002` | 200 con los datos nuevos |
| `eliminaUnProducto` | `DELETE /products/HS-004` y luego `GET` | 204 y después 404 |
| `creaUnPedidoConDescuentoVip` | `POST /orders` C-1 | 201, subtotal 359.70, descuento 35.97, total 323.73 |
| `rechazaUnPedidoSinStock` | `POST /orders` 5 × MS-002 | 409, `available` 3 |
| `rechazaUnPedidoSinItems` | `POST /orders` con `items: []` | 400, `errors[0].field = items` |
| `rechazaUnPedidoDeUnClienteInexistente` | `POST /orders` C-99 | 404 |
| `confirmaYNoPermiteVolverACancelarUnPedidoCancelado` | crear → confirm → cancel → cancel | 200, 200, 409 |
| `pedidoInexistenteResponde404` | `GET /orders/zzz` | 404 |

## Cómo se lee una prueba

```java
@Test
void rechazaUnPedidoSinStock() throws Exception {
    mockMvc.perform(post("/orders").contentType(MediaType.APPLICATION_JSON).content("""
                    { "customerId": "C-1", "items": [ { "sku": "MS-002", "quantity": 5 } ] }
                    """))
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.title").value("Stock insuficiente"))
            .andExpect(jsonPath("$.available").value(3));
}
```

| Parte | Qué hace |
|---|---|
| `perform(post(...))` | Arma la petición: verbo, URL, `Content-Type` y body |
| `"""..."""` | *Text block* de Java: el JSON se escribe tal cual, en varias líneas |
| `status().isConflict()` | El código HTTP debe ser 409 |
| `jsonPath("$.available")` | Lee un campo del JSON de respuesta. `$` es la raíz |

## Encadenar pasos con el `id` generado

El `id` de un pedido es aleatorio. Para confirmarlo, primero lo leemos de la respuesta:

```java
String body = mockMvc.perform(post("/orders")...)
        .andReturn().getResponse().getContentAsString();
String id = JsonPath.read(body, "$.id");

mockMvc.perform(post("/orders/{id}/confirm", id))
        .andExpect(jsonPath("$.status").value("CONFIRMED"));
```

`JsonPath` (de `com.jayway.jsonpath`) viene con `spring-boot-starter-test`.

## Probar a mano: `requests.http`

Además de las pruebas automáticas, `requests.http` tiene una petición por cada caso, incluidos los errores. Usa una variable para el pedido creado:

```http
# @name crearPedido
POST http://localhost:8081/orders
...

### Confirmar el pedido creado arriba
POST http://localhost:8081/orders/{{crearPedido.response.body.id}}/confirm
```
