# 02 · Arranque

[← 01 · Arquetipo](01-arquetipo.md) · [README](../README.md) · Siguiente: [03 · Arquitectura →](03-arquitectura.md)

---

## 1. La clase de arranque

```java
package pe.intevex.orders;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class OrdersServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(OrdersServiceApplication.class, args);
    }
}
```

Es un `main` normal de Java, como el de la sesión 1. La diferencia está en dos piezas.

### `@SpringBootApplication`

Una **anotación** es una etiqueta que empieza con `@` y le da información extra al código. Esta en particular **junta tres**:

| Anotación que incluye | Qué hace |
|---|---|
| `@SpringBootConfiguration` | Marca esta clase como fuente de configuración de Spring |
| `@EnableAutoConfiguration` | Activa la **autoconfiguración**: Spring Boot mira qué librerías hay en el classpath y configura lo necesario. ¿Hay Spring MVC y Tomcat? Levanta un servidor web. ¿Hay Jackson? Configura el JSON. ¿Hay Actuator? Publica `/actuator/health` |
| `@ComponentScan` | **Escanea** este paquete y todos los de debajo buscando clases anotadas (`@Service`, `@Repository`, `@RestController`) para crearlas |

> Por eso `OrdersServiceApplication` vive en `pe.intevex.orders`, el paquete raíz: todo lo que está debajo (`application`, `infrastructure`…) se descubre solo. Si pusieras una clase en `pe.intevex.otro`, Spring no la vería.

### `SpringApplication.run(...)`

Arranca el **contenedor de Spring** (el `ApplicationContext`): el objeto que crea, guarda y conecta todos los demás objetos de la aplicación.

---

## 2. Qué pasa al ejecutar `mvn spring-boot:run`

```mermaid
sequenceDiagram
    participant M as main()
    participant S as Spring
    participant T as Tomcat
    M->>S: SpringApplication.run()
    S->>S: lee application.yml (y el perfil activo)
    S->>S: escanea pe.intevex.orders.*
    S->>S: crea InMemoryProductRepository (carga productos.csv)
    S->>S: crea ProductService (le pasa el repositorio)
    S->>S: crea ProductController (le pasa el servicio)
    S->>T: arranca Tomcat en el puerto 8081
    T-->>M: listo para recibir peticiones
```

1. **Lee la configuración**: `application.yml` y, si hay un perfil activo, `application-dev.yml` encima.
2. **Escanea** el paquete `pe.intevex.orders` y encuentra tres clases anotadas: `InMemoryProductRepository` (`@Repository`), `ProductService` (`@Service`) y `ProductController` (`@RestController`).
3. **Crea los objetos en orden de dependencias**. `ProductController` necesita un `ProductService`, que necesita un `ProductRepository`. Spring crea primero el repositorio, luego el servicio y al final el controller, pasando cada uno al constructor del siguiente.
4. Al crear el repositorio se ejecuta su constructor, que **carga `productos.csv`**. Si el archivo no existe, la aplicación **no arranca**.
5. **Levanta Tomcat** en el puerto 8081 y registra las rutas `/products` y `/products/{sku}`.

---

## 3. El log de arranque

Verás algo parecido a esto (las horas y algunos números cambian):

```
  .   ____          _            __ _ _
 /\\ / ___'_ __ _ _(_)_ __  __ _ \ \ \ \
( ( )\___ | '_ | '_| | '_ \/ _` | \ \ \ \
 \\/  ___)| |_)| | | | | || (_| |  ) ) ) )
  '  |____| .__|_| |_|_| |_\__, | / / / /
 =========|_|==============|___/=/_/_/_/
 :: Spring Boot ::                (v3.5.5)

INFO  pe.intevex.orders.OrdersServiceApplication : Starting OrdersServiceApplication using Java 21
INFO  pe.intevex.orders.OrdersServiceApplication : No active profile set, falling back to 1 default profile: "default"
INFO  o.s.b.w.embedded.tomcat.TomcatWebServer    : Tomcat initialized with port 8081 (http)
INFO  o.s.b.a.e.web.EndpointLinksResolver        : Exposing 2 endpoints beneath base path '/actuator'
INFO  o.s.b.w.embedded.tomcat.TomcatWebServer    : Tomcat started on port 8081 (http) with context path '/'
INFO  pe.intevex.orders.OrdersServiceApplication : Started OrdersServiceApplication in 1.9 seconds
```

| Línea | Qué te dice |
|---|---|
| `No active profile set` | No activaste ningún perfil: usa solo `application.yml` |
| `Tomcat initialized with port 8081` | Leyó `server.port: 8081` |
| `Exposing 2 endpoints beneath base path '/actuator'` | `health` e `info`, los que expusimos en `application.yml` |
| `Started OrdersServiceApplication in 1.9 seconds` | **Listo**: ya puedes llamar a la API |

---

## 4. Detener el servicio

En la terminal, **Ctrl + C**. En IntelliJ, el botón rojo ■.

---

## Error común

> **"Web server failed to start. Port 8081 was already in use."**: ya tienes otra instancia corriendo (quizá en otra terminal o en IntelliJ). Detenla o cambia el puerto en `application.yml`.

[← 01 · Arquetipo](01-arquetipo.md) · [README](../README.md) · Siguiente: [03 · Arquitectura →](03-arquitectura.md)
