# Sesión 5 · API REST completa y manejo de errores

**Java y Microservicios con Kafka · Intevex Academy · Módulo 2: APIs REST con Spring Boot**

## Qué hay en esta carpeta

| Carpeta / archivo | Qué es | Cuándo abrirlo |
|---|---|---|
| `orders-service/` | El servicio **como iría a producción** al cierre de la clase, con su guía en `docs/` | Primero: para entender y repasar el servicio |
| `orders-service-all/` | El mismo servicio + las demos de clase (paquete `practica`, perfil `practica`) | Para repetir lo que vimos en vivo |
| `TAREA-5.md` | La tarea de la sesión | Después de repasar. Trabaja sobre tu copia de `orders-service` |
| `RETOS-PRO.md` | Retos opcionales para ir más a fondo | Si ya terminaste la tarea |

## Objetivos

- Completar el CRUD de productos con los verbos y códigos HTTP correctos (201 + `Location`, 204, 404, 409).
- Crear, consultar, confirmar y cancelar pedidos, reutilizando las reglas del dominio del Módulo 1.
- Separar los DTOs de entrada y salida del dominio, y validarlos con Bean Validation (`@Valid`).
- Responder todos los errores con `ProblemDetail` desde un solo `@RestControllerAdvice`.
- Registrar una clase sin anotaciones como bean con `@Configuration` y `@Bean`.

## Cómo ejecutar

```bash
cd orders-service
mvn clean verify       # 13 pruebas → BUILD SUCCESS
mvn spring-boot:run    # http://localhost:8081
```

Prueba los endpoints con `requests.http` desde IntelliJ.

## Qué cambió respecto de la sesión 4

Escritura de productos, clientes (Tarea 4), pedidos, validación y manejo global de errores. El detalle archivo por archivo está en `orders-service/docs/01-que-cambio.md`.
