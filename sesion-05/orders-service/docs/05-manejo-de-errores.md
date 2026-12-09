# 05 · Manejo de errores

[← 04 · DTOs y validación](04-dtos-y-validacion.md) · [README](../README.md) · Siguiente: [06 · Pedidos →](06-pedidos.md)

---

## El problema

Sin manejo de errores, una excepción que sale del controller termina en un **500** genérico:

```json
{ "timestamp": "...", "status": 500, "error": "Internal Server Error", "path": "/orders" }
```

El cliente no sabe si se equivocó él, si falta stock o si el servidor se cayó. (Demo: `/practica/errores/no-manejado` en `orders-service-all`.)

La solución ingenua es un `try/catch` en cada método de cada controller. Con 11 endpoints y 8 excepciones, eso es mucho código repetido y fácil de olvidar.

## La solución: un manejador global

```java
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler({ProductNotFoundException.class, CustomerNotFoundException.class, OrderNotFoundException.class})
    public ProblemDetail handleNotFound(RuntimeException ex, HttpServletRequest request) {
        return problem(HttpStatus.NOT_FOUND, "Recurso no encontrado", ex.getMessage(), request);
    }
    ...
}
```

| Pieza | Qué hace |
|---|---|
| `@RestControllerAdvice` | Una clase que "aconseja" a **todos** los controllers. Spring la registra como bean |
| `@ExceptionHandler(X.class)` | "Si cualquier controller deja salir una `X`, ejecuta este método" |
| Parámetros del método | La excepción y, si lo necesitas, el `HttpServletRequest` (para la URL) |
| Lo que devuelve | La respuesta HTTP. Aquí un `ProblemDetail`, que ya trae su código de estado |

Así, el servicio y el dominio solo **lanzan** excepciones con significado de negocio; el handler decide **cómo** se ven por HTTP. Un solo lugar, y todas las respuestas de error iguales.

## `ProblemDetail` (RFC 9457)

Es el formato estándar para errores de APIs HTTP. Spring lo trae como clase (`org.springframework.http.ProblemDetail`) y Jackson la convierte a JSON con `Content-Type: application/problem+json`.

```json
{
  "type": "about:blank",
  "title": "Recurso no encontrado",
  "status": 404,
  "detail": "No existe un producto con SKU XX-999",
  "instance": "/products/XX-999"
}
```

| Campo | Qué es | De dónde sale aquí |
|---|---|---|
| `type` | URI que identifica la clase de problema | `about:blank` por defecto (ver Retos Pro) |
| `title` | Resumen corto y fijo del tipo de error | Lo ponemos en cada handler |
| `status` | El código HTTP, repetido en el body | `forStatusAndDetail(status, ...)` |
| `detail` | Explicación de **este** caso | `ex.getMessage()` |
| `instance` | Qué petición falló | `request.getRequestURI()` |
| (extras) | Lo que quieras agregar | `setProperty("available", 3)` |

El helper que arma todos:

```java
private ProblemDetail problem(HttpStatus status, String title, String detail, HttpServletRequest request) {
    ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, detail);
    problem.setTitle(title);
    problem.setInstance(URI.create(request.getRequestURI()));
    return problem;
}
```

## La tabla de traducción completa

| Excepción | Quién la lanza | HTTP | `title` |
|---|---|---|---|
| `ProductNotFoundException` | `ProductService.getBySku`, `OrderService.create` | 404 | Recurso no encontrado |
| `CustomerNotFoundException` | `CustomerService.getById`, `OrderService.create` | 404 | Recurso no encontrado |
| `OrderNotFoundException` | `OrderService.find` | 404 | Recurso no encontrado |
| `DuplicateSkuException` | `ProductService.create` | 409 | Producto duplicado |
| `InsufficientStockException` | `Order.addItem` | 409 | Stock insuficiente (+ `sku`, `requested`, `available`) |
| `InvalidOrderStateException` | `Order.confirm/cancel/markAsPaid` | 409 | Operación no permitida |
| `InvalidQuantityException` | `Order.addItem` | 400 | Datos inválidos |
| `IllegalArgumentException` | Constructores de `Product`, `Money` | 400 | Datos inválidos |
| `MethodArgumentNotValidException` | Spring, al fallar `@Valid` | 400 | Datos inválidos (+ `errors`) |
| `HttpMessageNotReadableException` | Spring, si el JSON no se puede leer | 400 | Cuerpo de la petición inválido |

### Errores con datos: stock insuficiente

`InsufficientStockException` guarda `sku`, `requested` y `available` desde la sesión 3. El handler los pasa al cliente:

```java
problem.setProperty("sku", ex.getSku());
problem.setProperty("requested", ex.getRequested());
problem.setProperty("available", ex.getAvailable());
```

Así un frontend puede mostrar "Solo quedan 3" sin tener que leer el texto del mensaje.

### Errores de validación: la lista de campos

```java
@ExceptionHandler(MethodArgumentNotValidException.class)
public ProblemDetail handleValidation(MethodArgumentNotValidException ex, HttpServletRequest request) {
    List<Map<String, String>> errors = ex.getBindingResult().getFieldErrors().stream()
            .map(error -> Map.of("field", error.getField(), "message", String.valueOf(error.getDefaultMessage())))
            .toList();
    ProblemDetail problem = problem(HttpStatus.BAD_REQUEST, "Datos inválidos",
            "La petición tiene " + errors.size() + " error(es)", request);
    problem.setProperty("errors", errors);
    return problem;
}
```

```json
{
  "title": "Datos inválidos",
  "status": 400,
  "detail": "La petición tiene 2 error(es)",
  "instance": "/products",
  "errors": [
    { "field": "name", "message": "es obligatorio" },
    { "field": "price", "message": "debe ser mayor que 0" }
  ]
}
```

> El orden de `errors` no está garantizado: Bean Validation no revisa los campos en un orden fijo.

## ¿Y las excepciones que no están en la tabla?

Siguen terminando en 500. Es a propósito: un 500 significa "esto no lo esperábamos" y hay que investigarlo. No agregamos un `@ExceptionHandler(Exception.class)` que esconda todo con un 400 o un 200.

## Reglas que seguimos

1. **Ningún controller tiene `try/catch`.**
2. **Cada excepción del dominio se traduce a un solo código HTTP**, en un solo lugar.
3. **El dominio no conoce HTTP**: lanza `InsufficientStockException`, no "409". Quien decide el 409 es la web.
4. **El `detail` es para personas, las propiedades extra son para programas.**
