# 01 · Arquetipo y `pom.xml`

[← Volver al README](../README.md) · Siguiente: [02 · Arranque →](02-arranque.md)

Un **arquetipo** es el esqueleto con el que nace un proyecto: carpetas, archivo de construcción y una clase de arranque. En Spring Boot ese esqueleto lo genera **Spring Initializr**.

---

## 1. Cómo se creó el proyecto

En [start.spring.io](https://start.spring.io) (o en IntelliJ: *New Project → Spring Boot*):

| Campo | Valor | Por qué |
|---|---|---|
| Project | **Maven** | La herramienta de construcción que usamos desde la sesión 1 |
| Language | **Java** | |
| Spring Boot | **3.5.x** | La versión estable que usamos en el curso |
| Group | `pe.intevex` | Identifica a la organización: dominio al revés |
| Artifact | `orders-service` | Nombre del proyecto y del `.jar` |
| Package name | `pe.intevex.orders` | Paquete raíz, el mismo del Módulo 1 |
| Packaging | **Jar** | Spring Boot trae su propio servidor: no hace falta un `.war` |
| Java | **21** | LTS, la que usamos en todo el curso |
| Dependencies | Spring Web · Validation · Spring Boot Actuator | Ver sección 3 |

Initializr descarga un `.zip`. Lo descomprimimos, copiamos dentro el dominio de la sesión 3 y agregamos nuestras capas.

---

## 2. Estructura de carpetas de Maven

Maven espera una estructura fija (**convención sobre configuración**): si respetas las carpetas, no tienes que decirle dónde está nada.

```
orders-service/
├── pom.xml                  la "receta" del proyecto
├── src/main/java/           código de la aplicación
├── src/main/resources/      archivos que no son código: application.yml, productos.csv
├── src/test/java/           pruebas
└── target/                  lo que genera Maven al compilar (no se sube a Git)
```

Todo lo que está en `src/main/resources` termina en el **classpath**: por eso `CatalogLoader` encuentra `productos.csv` con `getResourceAsStream("/productos.csv")`.

---

## 3. El `pom.xml` línea por línea

```xml
<parent>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-parent</artifactId>
    <version>3.5.5</version>
    <relativePath/>
</parent>
```

**`<parent>`**: nuestro `pom.xml` **hereda** de otro, el de Spring Boot. Ese padre trae:

- La **versión de cada librería** (Spring, Jackson, Tomcat, JUnit…) probada para que funcionen juntas.
- La configuración del compilador, la codificación UTF-8 y los plugins por defecto.

`<relativePath/>` vacío le dice a Maven que el padre no está en una carpeta vecina: lo descarga del repositorio.

```xml
<groupId>pe.intevex</groupId>
<artifactId>orders-service</artifactId>
<version>1.0.0</version>
```

Las **coordenadas** del proyecto: quién lo hace, cómo se llama y qué versión es. El `.jar` resultante será `orders-service-1.0.0.jar`.

```xml
<properties>
    <java.version>21</java.version>
</properties>
```

El padre de Spring Boot lee `java.version` y configura el compilador para Java 21. Es el equivalente a `maven.compiler.release` que usamos en la sesión 1.

### Las dependencias: los *starters*

Un **starter** es una dependencia que trae **un grupo de librerías** listas para un propósito. Fíjate que **no llevan `<version>`**: la pone el `parent`.

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-web</artifactId>
</dependency>
```

**`spring-boot-starter-web`**: todo lo necesario para una API REST.
- **Spring MVC**: recibe peticiones HTTP y las dirige al método correcto (`@GetMapping`…).
- **Tomcat embebido**: el servidor web viene **dentro** de la aplicación. No instalas nada aparte.
- **Jackson**: convierte objetos Java a JSON y al revés.

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-validation</artifactId>
</dependency>
```

**`spring-boot-starter-validation`**: Bean Validation (`@NotBlank`, `@Positive`, `@Valid`). Hoy no se usa todavía; la dejamos lista para la sesión 5.

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-actuator</artifactId>
</dependency>
```

**`spring-boot-starter-actuator`**: endpoints de **operación** para saber si el servicio está vivo (`/actuator/health`) y qué versión corre (`/actuator/info`). En producción los usan los balanceadores y Kubernetes.

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-test</artifactId>
    <scope>test</scope>
</dependency>
```

**`spring-boot-starter-test`**: JUnit 5, AssertJ, Mockito y MockMvc. **`<scope>test</scope>`** significa que solo está disponible en `src/test`: no viaja dentro del `.jar` de producción.

### El plugin

```xml
<plugin>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-maven-plugin</artifactId>
</plugin>
```

Agrega a Maven los comandos de Spring Boot:

| Comando | Qué hace |
|---|---|
| `mvn spring-boot:run` | Compila y levanta el servicio |
| `mvn package` | Genera un **jar ejecutable** ("fat jar") con todas las librerías dentro |
| `java -jar target/orders-service-1.0.0.jar` | Ejecuta ese jar en cualquier máquina con Java 21 |

---

## 4. Comandos que vas a usar

| Comando | Para qué |
|---|---|
| `mvn clean verify` | Borra `target/`, compila y corre las pruebas. Úsalo antes de cada commit |
| `mvn spring-boot:run` | Levanta el servicio en el puerto 8081 |
| `mvn spring-boot:run -Dspring-boot.run.profiles=dev` | Lo levanta con el perfil `dev` |
| `mvn dependency:tree` | Muestra todas las librerías que trajeron los starters |

---

## Error común

> **"Unsupported class file major version 65"** o **"release version 21 not supported"**: Maven está usando otro JDK. Revisa `mvn -v`: debe decir `Java version: 21`. Si no, corrige `JAVA_HOME`.

[← Volver al README](../README.md) · Siguiente: [02 · Arranque →](02-arranque.md)
