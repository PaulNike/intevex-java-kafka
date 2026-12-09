# 10 · Autoevaluación

[← 09 · Glosario](09-glosario.md) · [README](../README.md)

Responde cada pregunta antes de abrir la respuesta. Si fallas más de tres, vuelve a la guía que se indica.

---

**1.** ¿Qué código debe responder `POST /products` cuando crea el producto, y qué header lo acompaña?

<details><summary>Respuesta</summary>

201 Created, con `Location: /products/{sku}` apuntando al producto nuevo. → Guía 02
</details>

**2.** ¿Por qué reintentar `PUT /products/KB-001` es seguro y reintentar `POST /orders` no?

<details><summary>Respuesta</summary>

PUT es idempotente: el mismo body deja el mismo producto aunque se mande diez veces. POST no: cada llamada crea un pedido nuevo. → Guía 02
</details>

**3.** Pedir 10 mouses cuando hay 3 responde 409. Mandar `"quantity": 0` responde 400. ¿Por qué códigos distintos?

<details><summary>Respuesta</summary>

`quantity: 0` está mal siempre: repetir la petición igual nunca funcionará (400). Pedir 10 está bien escrito, pero choca con el stock actual; si llega stock, la misma petición pasaría (409). → Guía 02
</details>

**4.** ¿Por qué confirmar un pedido es `POST /orders/{id}/confirm` y no `PUT /orders/{id}` con `{"status":"CONFIRMED"}`?

<details><summary>Respuesta</summary>

Con PUT el cliente podría mandar cualquier estado y saltarse las reglas. Con una acción, la regla vive en `Order.confirm()` y solo se permite lo que el dominio acepta. → Guía 02
</details>

**5.** `ProductService.getBySku` lanza una excepción, pero `ProductRepository.findBySku` devuelve `Optional`. ¿Por qué esa diferencia?

<details><summary>Respuesta</summary>

Para el repositorio, no encontrar algo es un resultado normal. El servicio conoce el caso de uso y sabe que, ahí, el producto tiene que existir: si no, es un error de negocio. → Guía 01
</details>

**6.** ¿Por qué el SKU repetido se revisa en `ProductService` y no en el constructor de `Product`?

<details><summary>Respuesta</summary>

Un producto no conoce a los demás. El servicio sí puede consultar al repositorio con `existsBySku`. → Guía 03
</details>

**7.** Quitas `@Valid` del parámetro de `create` en `ProductController`. ¿Qué pasa con un body con `"name": ""`?

<details><summary>Respuesta</summary>

Las anotaciones no se revisan y la petición entra al controller. El constructor de `Product` lanza `IllegalArgumentException` ("El nombre es obligatorio") y el handler responde 400, pero sin la lista `errors` por campo. Si el dato no lo validara el dominio, se guardaría mal. → Guía 04
</details>

**8.** `price` tiene `@NotNull` y `@Positive`. ¿Qué pasaría con solo `@Positive` si el JSON no trae `price`?

<details><summary>Respuesta</summary>

`@Positive` considera válido el `null`, así que pasaría la validación y fallaría después en `Money.soles(null)`. → Guía 04
</details>

**9.** Mandas `"items": [ { "sku": "", "quantity": 0 } ]`. ¿Qué hace que la respuesta sea 400 con `items[0].sku` e `items[0].quantity`?

<details><summary>Respuesta</summary>

El `@Valid` dentro del tipo de la lista: `List<@Valid OrderItemRequest>`. Sin él, solo se valida que la lista no esté vacía. → Guía 04
</details>

**10.** ¿Por qué `OrderService.create` recibe `List<OrderLine>` y no `List<OrderItemRequest>`?

<details><summary>Respuesta</summary>

`OrderItemRequest` es de la capa web. La aplicación no debe depender de `infrastructure.web`; así otro adaptador (un consumidor de Kafka, por ejemplo) puede llamar al mismo servicio. → Guía 04
</details>

**11.** ¿Qué hacen `@RestControllerAdvice` y `@ExceptionHandler` juntos?

<details><summary>Respuesta</summary>

`@RestControllerAdvice` marca una clase que aplica a todos los controllers. Cada método con `@ExceptionHandler(X.class)` se ejecuta cuando un controller deja salir una `X`, y lo que devuelve es la respuesta HTTP. → Guía 05
</details>

**12.** Nombra los cinco campos estándar de un `ProblemDetail` y de dónde sale cada uno en nuestro handler.

<details><summary>Respuesta</summary>

`type` (por defecto `about:blank`), `title` (lo fijamos por handler), `status` (el `HttpStatus`), `detail` (`ex.getMessage()`) e `instance` (`request.getRequestURI()`). → Guía 05
</details>

**13.** ¿Por qué no agregamos un `@ExceptionHandler(Exception.class)` que responda 400 a todo lo demás?

<details><summary>Respuesta</summary>

Escondería errores que no esperábamos. Un 500 avisa que hay algo que investigar o que falta manejar. → Guía 05
</details>

**14.** Si en `OrderService.create` la segunda línea no tiene stock, ¿se guarda el pedido con la primera línea?

<details><summary>Respuesta</summary>

No. `addItem` lanza la excepción antes de llegar a `orderRepository.save(order)`, así que el método se corta y no se guarda nada. → Guía 06
</details>

**15.** Creas tres pedidos de 3 mouses cada uno y los tres pasan. ¿Es un error?

<details><summary>Respuesta</summary>

No en esta sesión: el stock se revisa pero no se descuenta. En la sesión 8 lo hará `inventory-service` reservando el stock. → Guía 06
</details>

**16.** ¿Por qué `CustomerTypeDiscount` se registra con `@Bean` en vez de ponerle `@Component`?

<details><summary>Respuesta</summary>

Es una clase del dominio (Módulo 1) y no queremos que dependa de Spring. `@Bean` permite crear el bean desde fuera, en una clase `@Configuration`. → Guía 06
</details>

**17.** ¿Por qué `InMemoryOrderRepository` usa `ConcurrentHashMap` y no `HashMap`?

<details><summary>Respuesta</summary>

El repositorio es singleton y cada petición corre en un hilo distinto. Varias peticiones pueden escribir en el mismo mapa a la vez; `ConcurrentHashMap` soporta eso sin corromperse. → Guía 06
</details>

**18.** ¿Para qué sirve `@DirtiesContext(BEFORE_EACH_TEST_METHOD)` en las pruebas?

<details><summary>Respuesta</summary>

Los datos están en memoria y las pruebas los modifican. Con un contexto nuevo antes de cada prueba, ninguna depende del orden ni de lo que hizo otra. → Guía 08
</details>
