# Retos Pro · Sesión 5

Para quienes ya trabajaron con Spring Boot. No se califican: sirven para ir más a fondo.

## 1. Tu propia anotación de validación: `@Sku`

Todos los SKU del catálogo tienen el formato `AA-000` (dos letras mayúsculas, guion, tres dígitos). Crea una anotación `@Sku` con su `ConstraintValidator<Sku, String>` y úsala en `CreateProductRequest` y `OrderItemRequest`:

```java
public record CreateProductRequest(@Sku String sku, ...) { }
```

`POST /products` con `"sku": "teclado"` debe responder 400 con `errors[0].message = "debe tener el formato AA-000"`. Escribe una prueba unitaria del validador **sin levantar Spring**.

## 2. Un `type` que explique el error

En RFC 9457, `type` es una URI que identifica la clase de problema. Hoy todas nuestras respuestas dicen `"type": "about:blank"`. Asigna una URI por tipo de error:

```
https://api.intevex.pe/problems/not-found
https://api.intevex.pe/problems/insufficient-stock
https://api.intevex.pe/problems/validation
```

Agrega también una propiedad `timestamp` a **todas** las respuestas de error sin repetir código en cada `@ExceptionHandler`.

## 3. `Idempotency-Key` en `POST /orders`

Si la red falla y el cliente reintenta `POST /orders`, se crean dos pedidos. Acepta un header opcional `Idempotency-Key`: si llega una clave que ya se usó, responde el **mismo** pedido (mismo `id`, 201 y mismo `Location`) sin crear otro. Guarda las claves en un `ConcurrentHashMap`. Escribe la prueba que manda la misma petición dos veces.

Pregunta para tu README: ¿por qué `PUT` y `DELETE` no necesitan esto y `POST` sí?

## 4. Mensajes de validación en `messages.properties`

Saca los mensajes de las anotaciones (`message = "es obligatorio"`) a `src/main/resources/ValidationMessages.properties`:

```properties
product.sku.required=es obligatorio
product.price.positive=debe ser mayor que 0
```

y úsalos con `message = "{product.sku.required}"`. Bonus: crea `ValidationMessages_en.properties` y responde en inglés cuando el cliente mande `Accept-Language: en`.

## 5. Extiende `ResponseEntityExceptionHandler`

Cambia `GlobalExceptionHandler` para que extienda `ResponseEntityExceptionHandler` y activa `spring.mvc.problemdetails.enabled=true`. Prueba un método no permitido (`DELETE /orders`) y un `Content-Type` incorrecto: ¿qué responde ahora y qué respondía antes? Explica en tu README qué excepciones de Spring MVC te ahorras manejar a mano.
