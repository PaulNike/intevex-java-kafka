# orders-service-all · Servicio + prácticas de la sesión 4

**Java y Microservicios con Kafka · Intevex Academy**

Es `orders-service` **más** todo lo que usamos para aprender en clase. Si quieres ver el servicio como iría a producción, abre `../orders-service`.

| Carpeta | Qué tiene |
|---|---|
| `../orders-service` | El servicio limpio: dominio, aplicación e infraestructura. Nada de prácticas |
| `orders-service-all` (aquí) | Lo mismo + el paquete `practica` con las demos de clase |

## Cómo ejecutar

```bash
mvn clean verify                                          # compila y corre las pruebas
mvn spring-boot:run                                       # el servicio normal, sin prácticas
mvn spring-boot:run -Dspring-boot.run.profiles=practica   # el servicio + las demos en consola
```

Las demos solo se activan con el perfil `practica` (`@Profile("practica")`): sin ese perfil, este proyecto se comporta igual que `orders-service`.

## Prácticas de la sesión 4

| Clase | Qué muestra |
|---|---|
| `practica/ioc/PracticaIocRunner` | Qué beans crea Spring, que un `@Service` es singleton y cómo elige entre dos implementaciones (`@Primary` y `@Qualifier`) |
| `practica/ioc/Notificador`, `NotificadorEmail`, `NotificadorWhatsApp` | Una interfaz con dos implementaciones |
| `practica/config/PracticaConfigRunner` | De dónde salen los valores: `application.yml`, el perfil activo y los argumentos de arranque |

Salida esperada con el perfil `practica`:

```
=== 1. Nuestros beans ===
- inMemoryProductRepository → InMemoryProductRepository
- notificadorEmail → NotificadorEmail
- notificadorWhatsApp → NotificadorWhatsApp
- ordersServiceApplication → OrdersServiceApplication
- practicaConfigRunner → PracticaConfigRunner
- practicaIocRunner → PracticaIocRunner
- productController → ProductController
- productService → ProductService

=== 2. Singleton ===
¿Misma instancia? true

=== 3. Varias implementaciones ===
Sin @Qualifier (gana @Primary): [EMAIL] Pedido confirmado
Con @Qualifier:                 [WHATSAPP] Pedido confirmado

=== 4. Configuración ===
Perfiles activos: [practica]
Puerto:           8081
Mensaje:          Bienvenido a orders-service (perfil practica)
```

> La lista de beans puede mostrar alguno más según la versión de Spring Boot; lo importante es ver los nuestros.

La tarea de la sesión está en `../TAREA-4.md` y los retos en `../RETOS-PRO.md`. Las soluciones se publican en `soluciones/sesion-04/` después de la fecha de entrega.
