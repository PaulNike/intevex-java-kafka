# 11 · Autoevaluación

[← 10 · Glosario](10-glosario.md) · [README](../README.md)

Responde cada pregunta antes de abrir la respuesta. Si fallas más de tres, vuelve a la guía que se indica.

---

**1.** ¿Por qué las dependencias del `pom.xml` no llevan `<version>`?

<details><summary>Respuesta</summary>

Porque las fija el `parent` (`spring-boot-starter-parent`), que trae versiones probadas para que todas las librerías funcionen juntas. → Guía 01
</details>

**2.** ¿Qué tres cosas activa `@SpringBootApplication`?

<details><summary>Respuesta</summary>

La autoconfiguración, el escaneo de componentes desde su paquete hacia abajo y la configuración de Spring. → Guía 02
</details>

**3.** Si creas una clase con `@Service` en el paquete `pe.intevex.utils`, ¿Spring la encuentra? ¿Por qué?

<details><summary>Respuesta</summary>

No. El escaneo empieza en el paquete de `OrdersServiceApplication` (`pe.intevex.orders`) y sigue hacia abajo. `pe.intevex.utils` está fuera. → Guía 02
</details>

**4.** ¿En qué orden crea Spring el repositorio, el servicio y el controller? ¿Cómo lo decide?

<details><summary>Respuesta</summary>

Repositorio, servicio y controller. Lo decide mirando los parámetros de cada constructor: el controller necesita el servicio y el servicio necesita el repositorio. → Guías 02 y 05
</details>

**5.** ¿Por qué `ProductService` recibe un `ProductRepository` y no un `InMemoryProductRepository`?

<details><summary>Respuesta</summary>

Para depender de la interfaz (el puerto) y no de una implementación. En la sesión 6 se cambia por un repositorio JPA sin tocar el servicio, y en las pruebas se le puede pasar uno falso. → Guías 03 y 05
</details>

**6.** ¿Cuántas instancias de `ProductService` hay si llegan 1 000 peticiones al mismo tiempo? ¿Qué implica eso?

<details><summary>Respuesta</summary>

Una sola (singleton). Por eso un servicio no debe guardar datos de una petición en sus campos: los compartirían todas. → Guía 05
</details>

**7.** Nombra dos ventajas de la inyección por constructor frente a `@Autowired` en un campo.

<details><summary>Respuesta</summary>

El campo puede ser `final`, se ve claramente qué necesita la clase y se puede probar con `new ProductService(repositorioFalso)` sin Spring. → Guía 05
</details>

**8.** ¿Qué responde `GET /products/XX-999` y qué línea de código lo decide?

<details><summary>Respuesta</summary>

404 Not Found. Lo decide `ResponseEntity.of(...)` en `ProductController.findBySku`, que recibe un `Optional` vacío. → Guías 06 y 07
</details>

**9.** Nombra dos razones para devolver `ProductResponse` y no `Product`.

<details><summary>Respuesta</summary>

El JSON es un contrato estable aunque cambie el dominio; eliges qué exponer; puedes aplanar campos (`price` y `currency`) y agregar calculados (`stockLevel`). → Guía 06
</details>

**10.** ¿Qué hace el `DispatcherServlet`?

<details><summary>Respuesta</summary>

Recibe cada petición de Tomcat, busca qué método de qué controller la atiende según la ruta y el método HTTP, le pasa los parámetros y entrega la respuesta para convertirla a JSON. → Guía 07
</details>

**11.** ¿Qué pasa si en `application.yml` cambias `orders.catalog.file` a `no-existe.csv`?

<details><summary>Respuesta</summary>

La aplicación no arranca. `CatalogLoader` no encuentra el recurso, lanza una `FileNotFoundException` (checked) que se traduce a `CatalogLoadException` (unchecked), y Spring no puede crear el bean `InMemoryProductRepository`. → Guías 06 y 08
</details>

**12.** ¿Cómo levantas el servicio con el perfil `dev` y qué cambia?

<details><summary>Respuesta</summary>

`mvn spring-boot:run -Dspring-boot.run.profiles=dev`. Se carga `application-dev.yml` encima de `application.yml` y los logs de `pe.intevex.orders` pasan a nivel DEBUG. → Guía 08
</details>

**13.** ¿Por qué `contextLoads()` está vacía y aun así es útil?

<details><summary>Respuesta</summary>

Porque `@SpringBootTest` levanta la aplicación completa antes de ejecutarla: si un bean, una propiedad o el CSV fallan, la prueba falla. → Guía 09
</details>

**14.** En `jsonPath("$[0].sku")`, ¿qué significa cada parte?

<details><summary>Respuesta</summary>

`$` es la raíz, `[0]` el primer elemento del arreglo y `.sku` su campo `sku`. → Guía 09
</details>

**15.** ¿Por qué `GET /products/in-stock` responde 404 con el código actual?

<details><summary>Respuesta</summary>

Porque Spring la interpreta como `/products/{sku}` con `sku = "in-stock"`, y no existe un producto con ese SKU. → Guía 07
</details>

---

[← 10 · Glosario](10-glosario.md) · [README](../README.md)
