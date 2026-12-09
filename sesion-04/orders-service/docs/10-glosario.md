# 10 · Glosario

[← 09 · Pruebas](09-pruebas.md) · [README](../README.md) · Siguiente: [11 · Autoevaluación →](11-autoevaluacion.md)

Todo lo nuevo de la sesión 4, en orden alfabético dentro de cada grupo. Lo del Módulo 1 (record, Optional, streams, enum…) está al final como repaso.

---

## Anotaciones de Spring

| Anotación | Qué hace | Dónde aparece |
|---|---|---|
| `@AutoConfigureMockMvc` | Prepara MockMvc para simular peticiones HTTP en las pruebas | `OrdersServiceApplicationTests` |
| `@Autowired` | Pide a Spring que inyecte un bean. En el código de producción no hace falta con un solo constructor; en las pruebas sí lo usamos | `OrdersServiceApplicationTests` |
| `@GetMapping` | El método atiende peticiones `GET` en la ruta indicada | `ProductController` |
| `@PathVariable` | Toma un valor de la ruta (`/products/{sku}`) y lo pasa como parámetro | `ProductController.findBySku` |
| `@Repository` | Crea un bean de acceso a datos | `InMemoryProductRepository` |
| `@RequestMapping` | Prefijo de ruta para todos los métodos de un controller | `ProductController` |
| `@RestController` | Crea un bean que atiende HTTP y responde en JSON | `ProductController` |
| `@Service` | Crea un bean con casos de uso | `ProductService` |
| `@SpringBootApplication` | Activa autoconfiguración, escaneo de componentes y configuración | `OrdersServiceApplication` |
| `@SpringBootTest` | Levanta la aplicación completa para una prueba | `OrdersServiceApplicationTests` |
| `@Value("${...}")` | Inyecta el valor de una propiedad de `application.yml` | `InMemoryProductRepository` |

## Anotaciones de Java y JUnit

| Anotación | Qué hace | Dónde aparece |
|---|---|---|
| `@Override` | Indica que el método implementa o sobrescribe uno heredado. Si el nombre no coincide, no compila | `InMemoryProductRepository` |
| `@Test` | Marca un método como prueba de JUnit 5 | `OrdersServiceApplicationTests` |

## Clases y métodos nuevos

| Elemento | Qué es | Dónde aparece |
|---|---|---|
| `MockMvc` | Cliente HTTP simulado para pruebas: llama a los controllers sin abrir un puerto | `OrdersServiceApplicationTests` |
| `jsonPath("$...")` | Revisa un campo del JSON de respuesta en una prueba | `OrdersServiceApplicationTests` |
| `ResponseEntity<T>` | La respuesta HTTP completa: código, cabeceras y cuerpo | `ProductController.findBySku` |
| `ResponseEntity.of(Optional)` | 200 con el cuerpo si hay valor, 404 si está vacío | `ProductController.findBySku` |
| `SpringApplication.run(...)` | Arranca el contenedor de Spring y el servidor web | `OrdersServiceApplication` |

## Conceptos

| Concepto | Definición en una frase | Dónde se ve |
|---|---|---|
| **Actuator** | Endpoints de operación para saber si el servicio está vivo y qué versión corre | `/actuator/health`, `/actuator/info` |
| **Adaptador** | Clase de infraestructura que implementa un puerto o recibe peticiones del exterior | `InMemoryProductRepository`, `ProductController` |
| **Arquetipo** | Esqueleto con el que nace un proyecto | Spring Initializr · guía 01 |
| **Autoconfiguración** | Spring Boot configura solo lo que encuentra en el classpath (Tomcat, Jackson…) | `@SpringBootApplication` |
| **Bean** | Objeto que Spring crea, guarda y entrega a quien lo necesite | `ProductService`, `ProductController`… |
| **Classpath** | Lugares donde Java busca clases y recursos. `src/main/resources` termina ahí | `productos.csv` |
| **Contenedor de Spring** (`ApplicationContext`) | El objeto que administra todos los beans | Lo crea `SpringApplication.run` |
| **Contrato (API)** | La forma acordada del JSON que recibe y devuelve el servicio | `ProductResponse` |
| **DispatcherServlet** | El componente de Spring MVC que recibe cada petición y la envía al método correcto | Guía 07 |
| **DTO** | Objeto que solo transporta datos hacia o desde fuera del servicio | `ProductResponse` |
| **Endpoint** | Una ruta + un método HTTP que la API atiende | `GET /products` |
| **Escaneo de componentes** | Spring recorre el paquete raíz y sus subpaquetes buscando clases anotadas | `@SpringBootApplication` |
| **Hexagonal (puertos y adaptadores)** | Arquitectura con el dominio al centro y la tecnología enchufada por interfaces | Guía 03 |
| **Inversión de control (IoC)** | No creas los objetos con `new`: el framework los crea y los conecta | Guía 05 |
| **Inyección de dependencias** | Un objeto recibe lo que necesita (por constructor) en vez de crearlo | Constructor de `ProductService` |
| **Jackson** | Librería que convierte objetos Java a JSON y al revés | Viene con `starter-web` |
| **JSON** | Formato de texto para intercambiar datos: `{"clave": valor}` | Respuestas de la API |
| **Parent (`pom.xml`)** | `pom.xml` del que heredamos versiones y configuración | `spring-boot-starter-parent` |
| **Perfil** | Juego de configuración para un entorno, activado con `spring.profiles.active` | `application-dev.yml` |
| **Propiedad** | Un valor de configuración con nombre (`server.port`) | `application.yml` |
| **Puerto (arquitectura)** | Interfaz que dice qué necesita la aplicación | `ProductRepository` |
| **Puerto (red)** | Número donde escucha el servidor | `8081` |
| **REST** | Estilo de API sobre HTTP: recursos con rutas (`/products`) y métodos (`GET`, `POST`…) | Toda la API |
| **Scope `test`** | Dependencia disponible solo en las pruebas | `spring-boot-starter-test` |
| **Singleton** | Una sola instancia para toda la aplicación. Es el alcance por defecto de un bean | `ProductService` |
| **Starter** | Dependencia que trae un grupo de librerías para un propósito | `spring-boot-starter-web` |
| **Tomcat embebido** | Servidor web que viaja dentro de la aplicación | Se levanta en el puerto 8081 |
| **Variable de ruta** | Parte de la URL que cambia (`{sku}`) | `/products/{sku}` |
| **YAML** | Formato de configuración donde la indentación marca la jerarquía | `application.yml` |

## Códigos HTTP que usamos

| Código | Nombre | Cuándo |
|---|---|---|
| 200 | OK | La petición salió bien y hay cuerpo |
| 404 | Not Found | El recurso no existe (SKU desconocido o ruta inexistente) |

## Repaso del Módulo 1 que aparece aquí

| Elemento | Sesión | Dónde se usa en el servicio |
|---|---|---|
| `record` | 2 | `ProductResponse`, `Money` |
| `enum` | 2 y 3 | `StockLevel` en el JSON |
| `interface` | 2 | `ProductRepository` |
| `Optional`, `map` | 3 | `findBySku` en todas las capas |
| Streams (`stream`, `map`, `toList`) | 3 | `ProductController.findAll` |
| Referencia a método (`ProductResponse::from`) | 3 | `ProductController` |
| `List.copyOf` | 3 | `ProductCatalog.findAll` |
| Excepción checked → unchecked | 3 | `CatalogLoader` al arrancar |
| Método de fábrica (`from`, `of`) | 2 | `ProductResponse.from`, `Product.of` |

[← 09 · Pruebas](09-pruebas.md) · [README](../README.md) · Siguiente: [11 · Autoevaluación →](11-autoevaluacion.md)
