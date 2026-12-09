# Retos Pro · Sesión 4

Para quienes ya trabajaron con Spring Boot. No se califican: sirven para ir más a fondo.

## 1. `@ConfigurationProperties` en vez de `@Value`

Reemplaza `@Value("${orders.catalog.file}")` por un record de configuración:

```java
@ConfigurationProperties(prefix = "orders.catalog")
public record CatalogProperties(String file) { }
```

Regístralo con `@EnableConfigurationProperties` o `@ConfigurationPropertiesScan` e inyéctalo en `InMemoryProductRepository`. Agrega una validación con `@Validated` y `@NotBlank` para que la aplicación **no arranque** si el archivo no está configurado.

## 2. Un `HealthIndicator` propio

Crea `CatalogHealthIndicator` que responda en `/actuator/health`:

```json
"catalog": { "status": "UP", "details": { "products": 4, "outOfStock": 1 } }
```

Si el catálogo está vacío, que reporte `DOWN`.

## 3. Un perfil con otro catálogo

Crea `productos-demo.csv` con 10 productos y un perfil `demo` (`application-demo.yml`) que lo use. Comprueba que `mvn spring-boot:run -Dspring-boot.run.profiles=demo` devuelve los 10.

## 4. Inyección por campo vs. por constructor

Cambia `ProductService` a inyección por campo (`@Autowired private ProductRepository repo;`) y escribe una prueba unitaria **sin Spring** con un repositorio falso. ¿Qué problema aparece? Vuelve a la inyección por constructor y escribe la misma prueba. Explica la diferencia en el README de tu repo.

## 5. `equals` y `hashCode` en un `Set`

En tu `InMemoryCustomerRepository`, cambia temporalmente el `Map` por un `Set<Customer>` (`HashSet`) y agrega dos clientes con el **mismo id** pero distinto nombre. ¿Cuántos quedan en el `Set`? ¿Cuál de los dos se queda?

Ahora comenta `equals` y `hashCode` en `Customer` y repite. Explica en el README de tu repo qué cambió y por qué una entidad compara solo por su id.

