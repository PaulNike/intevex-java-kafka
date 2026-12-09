# 08 · Configuración

[← 07 · Flujo de una petición](07-flujo-de-una-peticion.md) · [README](../README.md) · Siguiente: [09 · Pruebas →](09-pruebas.md)

---

## 1. `application.yml`

Spring Boot lee automáticamente `src/main/resources/application.yml` al arrancar. Está en **YAML**: un formato donde la **indentación con espacios** marca la jerarquía (nunca tabs).

```yaml
spring:
  application:
    name: orders-service
```

Nombre del servicio. Aparece en los logs y, más adelante, identifica al servicio entre los demás microservicios.

```yaml
server:
  port: 8081
```

Puerto donde escucha Tomcat. Por defecto sería 8080. Usamos 8081 porque en el curso cada servicio tiene su puerto: orders 8081, payments 8082, inventory 8083 y Kafka UI 8080.

```yaml
orders:
  catalog:
    file: productos.csv
```

Una **propiedad propia**: Spring no sabe nada de ella, la inventamos nosotros. La lee `InMemoryProductRepository` con `@Value("${orders.catalog.file}")`. Cada nivel de indentación es un punto en el nombre: `orders` → `catalog` → `file` = `orders.catalog.file`.

```yaml
management:
  endpoints:
    web:
      exposure:
        include: health,info
  endpoint:
    health:
      show-details: always
  info:
    env:
      enabled: true
```

Configuración de **Actuator**:

| Propiedad | Qué hace |
|---|---|
| `management.endpoints.web.exposure.include: health,info` | Publica solo `/actuator/health` y `/actuator/info`. Hay más (`metrics`, `env`, `beans`…), pero exponerlos todos en producción es un riesgo de seguridad |
| `management.endpoint.health.show-details: always` | `/actuator/health` muestra el detalle de cada componente (espacio en disco, etc.), no solo `UP` |
| `management.info.env.enabled: true` | `/actuator/info` muestra las propiedades que empiezan con `info.` |

```yaml
info:
  app:
    name: orders-service
    description: API de pedidos · Java y Microservicios con Kafka
    version: 1.0.0
```

Lo que responde `/actuator/info`:

```json
{ "app": { "name": "orders-service", "description": "API de pedidos · ...", "version": "1.0.0" } }
```

---

## 2. `@Value`: leer una propiedad

```java
public InMemoryProductRepository(@Value("${orders.catalog.file}") String catalogFile)
```

- `${...}` es una **expresión de propiedad**: Spring busca `orders.catalog.file` y pone su valor.
- Si la propiedad no existe, **la aplicación no arranca** ("Could not resolve placeholder"). Para dar un valor por defecto: `${orders.catalog.file:productos.csv}`.

---

## 3. Perfiles

Un **perfil** es un juego de configuración para un entorno: desarrollo, pruebas, producción…

```yaml
# application-dev.yml
logging:
  level:
    pe.intevex.orders: DEBUG
```

`application-dev.yml` **solo se carga si el perfil `dev` está activo**, y **encima** de `application.yml`: lo que define reemplaza; lo demás se hereda.

Cómo activarlo:

```bash
mvn spring-boot:run -Dspring-boot.run.profiles=dev
java -jar target/orders-service-1.0.0.jar --spring.profiles.active=dev
```

En IntelliJ: *Run → Edit Configurations → Active profiles: `dev`*.

En el log verás `The following 1 profile is active: "dev"`.

### ¿Qué hace `logging.level`?

Define desde qué nivel se muestran los mensajes de log de un paquete: `TRACE` < `DEBUG` < `INFO` < `WARN` < `ERROR`. Por defecto es `INFO`. Con `DEBUG` en `pe.intevex.orders` ves más detalle de **nuestro** código, sin llenarte de mensajes de Spring.

---

## 4. Cambiar una propiedad sin tocar archivos

Al arrancar puedes pasar cualquier propiedad, y gana sobre el `application.yml`:

```bash
mvn spring-boot:run -Dspring-boot.run.arguments=--server.port=9090
```

Así se configura un servicio en producción: el mismo `.jar` con distintos valores por entorno.

---

## Error común

> Un espacio de menos en el YAML. `server:` seguido de `port: 8081` **sin** indentar hace que `port` quede al mismo nivel que `server` y Spring lo ignore: el servicio arranca en 8080. Indenta siempre con 2 espacios.

[← 07 · Flujo de una petición](07-flujo-de-una-peticion.md) · [README](../README.md) · Siguiente: [09 · Pruebas →](09-pruebas.md)
