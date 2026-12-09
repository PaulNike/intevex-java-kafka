# orders-service-all · Servicio + prácticas de la sesión 5

**Java y Microservicios con Kafka · Intevex Academy**

Es `orders-service` **más** las demos que usamos en clase. Para ver el servicio como iría a producción, abre `../orders-service`.

| Carpeta | Qué tiene |
|---|---|
| `../orders-service` | El servicio limpio, con su guía en `docs/` |
| `orders-service-all` (aquí) | Lo mismo + el paquete `practica` y `requests-practica.http` |

## Cómo ejecutar

```bash
mvn clean verify                                          # compila y corre las pruebas
mvn spring-boot:run -Dspring-boot.run.profiles=practica   # el servicio + las demos
```

Sin el perfil `practica`, este proyecto se comporta igual que `orders-service`.

## Prácticas de la sesión 5

Ábrelas con `requests-practica.http`.

| Demo | Qué muestra |
|---|---|
| `GET /practica/errores/no-manejado` | Una excepción que `GlobalExceptionHandler` no conoce: Spring responde un **500** genérico y el cliente no sabe qué pasó |
| `GET /practica/errores/manejado` | Una excepción del dominio que el handler sí conoce: **404** con un `ProblemDetail` claro |
| `POST /practica/validacion/sin-valid` | El mismo DTO **sin `@Valid`**: las anotaciones no se revisan y los datos inválidos pasan (200) |
| `POST /practica/validacion/con-valid` | **Con `@Valid`**: 400 con la lista de campos que fallaron |
| `POST /practica/validacion/lista-sin-valid-interno` | La lista se valida (no vacía), pero **cada ítem no** (200 con cantidad 0) |
| `POST /practica/validacion/lista-con-valid-interno` | Con `List<@Valid OrderItemRequest>` también se valida cada ítem (400 con `items[0].quantity`) |

La tarea está en `../TAREA-5.md` y los retos en `../RETOS-PRO.md`.
