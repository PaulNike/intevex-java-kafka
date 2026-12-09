# 09 · Glosario

[← 08 · Pruebas](08-pruebas.md) · [README](../README.md) · Siguiente: [10 · Autoevaluación →](10-autoevaluacion.md)

| Término | Qué es |
|---|---|
| **Recurso** | La "cosa" que nombra una URL: un producto, un pedido, la colección de clientes |
| **CRUD** | Create, Read, Update, Delete: las cuatro operaciones básicas sobre un recurso |
| **Verbo HTTP** | GET, POST, PUT, PATCH, DELETE: qué hacer con el recurso |
| **Idempotente** | Una operación que deja el sistema igual si se repite: GET, PUT, DELETE sí; POST no |
| **Código de estado** | El número de la respuesta: 2xx éxito, 4xx error del cliente, 5xx error del servidor |
| **201 Created** | Se creó algo. Va con `Location` |
| **204 No Content** | Salió bien y no hay body |
| **400 Bad Request** | Los datos enviados están mal; repetir igual siempre falla |
| **404 Not Found** | El recurso no existe |
| **409 Conflict** | La petición es válida pero choca con el estado actual |
| **`Location`** | Header que indica la URL del recurso recién creado |
| **DTO** | Data Transfer Object: record que define el JSON que entra (request) o sale (response) |
| **Mapeo** | Convertir entre DTO y dominio (`from(...)`, construir `OrderLine`) |
| **`@RequestBody`** | Convierte el JSON del body en un objeto Java |
| **Jackson** | La librería que convierte JSON ↔ objetos Java |
| **Bean Validation** | Estándar `jakarta.validation` para validar objetos con anotaciones |
| **`@Valid`** | Pide a Spring que valide el objeto. En un tipo genérico (`List<@Valid X>`) valida cada elemento |
| **`@NotNull` / `@NotBlank` / `@NotEmpty`** | No nulo / texto no vacío ni en blanco / colección o texto no vacío |
| **`@Positive` / `@PositiveOrZero`** | Mayor que 0 / mayor o igual que 0 |
| **`MethodArgumentNotValidException`** | La excepción que lanza Spring cuando falla `@Valid` en un `@RequestBody` |
| **`HttpMessageNotReadableException`** | La excepción que lanza Spring cuando el JSON no se puede leer |
| **`@RestControllerAdvice`** | Clase que aplica a todos los controllers; aquí la usamos para manejar errores |
| **`@ExceptionHandler`** | Método que atiende un tipo de excepción y devuelve la respuesta |
| **`ProblemDetail`** | Clase de Spring para el formato estándar de errores (RFC 9457) |
| **RFC 9457** | Estándar "Problem Details for HTTP APIs": `type`, `title`, `status`, `detail`, `instance` |
| **`@Configuration`** | Clase con métodos `@Bean` que definen beans |
| **`@Bean`** | Método cuyo resultado Spring registra como bean |
| **Singleton** | Un solo objeto del bean para toda la aplicación (el alcance por defecto en Spring) |
| **`ConcurrentHashMap`** | Mapa seguro para escrituras desde varios hilos a la vez |
| **Orquestar** | Lo que hace el servicio: buscar lo necesario y pedirle al dominio que actúe |
| **Transición de estado** | Pasar un pedido de un `OrderStatus` a otro, según las reglas de `canTransitionTo` |
| **MockMvc** | Cliente HTTP falso para probar controllers sin abrir un puerto |
| **`@DirtiesContext`** | Le dice a Spring que descarte el contexto (y sus datos en memoria) |
| **`JsonPath`** | Expresiones como `$.items[0].sku` para leer partes de un JSON |
