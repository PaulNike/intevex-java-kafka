# 09 · Pruebas

[← 08 · Configuración](08-configuracion.md) · [README](../README.md) · Siguiente: [10 · Glosario →](10-glosario.md)

---

## 1. La clase completa

```java
package pe.intevex.orders;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class OrdersServiceApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void contextLoads() {
    }

    @Test
    void listaLosCuatroProductosDelCatalogo() throws Exception {
        mockMvc.perform(get("/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(4))
                .andExpect(jsonPath("$[0].sku").value("KB-001"));
    }

    @Test
    void buscaUnProductoPorSku() throws Exception {
        mockMvc.perform(get("/products/MS-002"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Mouse inalámbrico"))
                .andExpect(jsonPath("$.price").value(79.90))
                .andExpect(jsonPath("$.stockLevel").value("LOW"));
    }

    @Test
    void responde404SiElSkuNoExiste() throws Exception {
        mockMvc.perform(get("/products/XX-999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void actuatorHealthEstaArriba() throws Exception {
        mockMvc.perform(get("/actuator/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));
    }
}
```

---

## 2. Pieza por pieza

| Pieza | Qué hace |
|---|---|
| `@SpringBootTest` | Levanta **la aplicación completa** para la prueba: lee `application.yml`, crea todos los beans y carga el CSV |
| `@AutoConfigureMockMvc` | Prepara un **MockMvc**: un cliente HTTP simulado que llama a los controllers sin abrir un puerto real |
| `@Autowired private MockMvc mockMvc` | En las pruebas sí usamos `@Autowired` en campos: JUnit crea la clase de prueba y no podemos usar su constructor de la forma habitual |
| `@Test` | Marca un método como prueba (JUnit 5). Se ejecuta con `mvn test` o `mvn verify` |
| `throws Exception` | `perform` puede lanzar excepciones checked. En una prueba la dejamos subir: si ocurre, la prueba falla |
| `import static ...` | Importa métodos estáticos para escribir `get(...)` en vez de `MockMvcRequestBuilders.get(...)` |

### `contextLoads()`

Está vacía a propósito. Si la aplicación **no puede arrancar** (un bean mal configurado, el CSV no existe, una propiedad que falta), `@SpringBootTest` falla antes de llegar aquí. Es la prueba más barata y la que más errores atrapa.

### Una petición simulada

```java
mockMvc.perform(get("/products/MS-002"))           // 1. hace GET /products/MS-002
        .andExpect(status().isOk())                // 2. espera código 200
        .andExpect(jsonPath("$.name")              // 3. en el JSON, el campo name...
                .value("Mouse inalámbrico"));      //    ...debe valer esto
```

### `jsonPath`: navegar el JSON

| Expresión | Significa |
|---|---|
| `$` | La raíz del JSON |
| `$.name` | El campo `name` del objeto raíz |
| `$[0]` | El primer elemento de un arreglo |
| `$[0].sku` | El `sku` del primer elemento |
| `$.length()` | Cuántos elementos tiene el arreglo |

---

## 3. Correr las pruebas

```bash
mvn clean verify                       # todas
mvn test -Dtest=OrdersServiceApplicationTests#buscaUnProductoPorSku   # una sola
```

En IntelliJ: el ▶ verde junto a la clase o a cada método.

Si todo pasa:

```
[INFO] Tests run: 5, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

---

## 4. Leer una prueba que falla

Si cambias el nombre del mouse en el CSV y corres las pruebas:

```
[ERROR] buscaUnProductoPorSku  Time elapsed: 0.05 s  <<< FAILURE!
java.lang.AssertionError: JSON path "$.name" expected:<Mouse inalámbrico> but was:<Mouse>
```

Léelo así: **qué prueba** (`buscaUnProductoPorSku`), **qué se revisaba** (`$.name`), **qué se esperaba** y **qué llegó**. Casi siempre la respuesta está en esa línea.

---

## 5. Qué viene

`@SpringBootTest` es lento porque levanta todo. En la **sesión 7** vemos pruebas más finas: `@WebMvcTest` (solo el controller), Mockito (servicio con un repositorio falso) y Testcontainers (con una base de datos real en Docker).

---

## Error común

> **"Failed to load ApplicationContext"**: no es que tu prueba esté mal, es que **la aplicación no arranca**. Sube en el log hasta el primer `Caused by:`: ahí está el motivo real (un bean que falta, una propiedad mal escrita, el CSV que no se encuentra).

[← 08 · Configuración](08-configuracion.md) · [README](../README.md) · Siguiente: [10 · Glosario →](10-glosario.md)
