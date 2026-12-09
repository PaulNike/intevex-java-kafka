# 06 · Pedidos

[← 05 · Manejo de errores](05-manejo-de-errores.md) · [README](../README.md) · Siguiente: [07 · Flujo de una petición →](07-flujo-de-una-peticion.md)

---

## Las piezas

```mermaid
flowchart TB
    OC[OrderController] --> OS[OrderService]
    OS --> CR{{CustomerRepository}}
    OS --> PR{{ProductRepository}}
    OS --> OR{{OrderRepository}}
    OS --> DP{{DiscountPolicy}}
    DC[DiscountConfig<br/>@Bean] -. crea .-> DP
    OR -.-> IOR[InMemoryOrderRepository<br/>ConcurrentHashMap]
```

`OrderService` recibe **cuatro** dependencias por constructor. Spring las encuentra todas porque cada una es un bean: tres repositorios con `@Repository` y la política de descuento con `@Bean`.

## `OrderService.create`

```java
public OrderSummary create(String customerId, List<OrderLine> lines) {
    Customer customer = customerRepository.findById(customerId)
            .orElseThrow(() -> new CustomerNotFoundException(customerId));
    Order order = new Order(customer);
    for (OrderLine line : lines) {
        Product product = productRepository.findBySku(line.sku())
                .orElseThrow(() -> new ProductNotFoundException(line.sku()));
        order.addItem(product, line.quantity());   // Order valida cantidad y stock
    }
    orderRepository.save(order);
    return summarize(order);
}
```

| Paso | Si falla | HTTP |
|---|---|---|
| 1. Buscar al cliente | `CustomerNotFoundException` | 404 |
| 2. Crear el `Order` (estado `CREATED`) | | |
| 3. Por cada línea, buscar el producto | `ProductNotFoundException` | 404 |
| 4. `order.addItem(product, quantity)` | `InvalidQuantityException` / `InsufficientStockException` | 400 / 409 |
| 5. Guardar | | |
| 6. Calcular montos (`summarize`) | | |

**El servicio orquesta, el dominio decide.** `OrderService` no revisa el stock ni la cantidad: eso ya lo hace `Order.addItem` desde el Módulo 1. Si una línea falla, la excepción corta el método antes de `save`, así que **no queda un pedido a medias**.

### El stock no se descuenta

`addItem` revisa que haya stock, pero no lo resta. Puedes crear tres pedidos de 3 mouses y los tres pasan. Es a propósito: en la sesión 8 el stock pasa a ser responsabilidad de `inventory-service`, que lo **reserva**. Si lo descontáramos aquí, tendríamos que deshacerlo después.

## Confirmar y cancelar

```java
public OrderSummary confirm(String id) {
    Order order = find(id);            // 404 si no existe
    order.confirm();                   // 409 si el estado no lo permite
    orderRepository.save(order);
    return summarize(order);
}
```

Las transiciones las decide `OrderStatus`:

```
CREATED ──► CONFIRMED ──► PAID
   │            │
   └────────────┴──► CANCELLED
```

| Desde | Puede pasar a |
|---|---|
| `CREATED` | `CONFIRMED`, `CANCELLED` |
| `CONFIRMED` | `PAID`, `CANCELLED` |
| `PAID`, `CANCELLED` | nada |

Cancelar dos veces → `InvalidOrderStateException: No se puede pasar de CANCELLED a CANCELLED` → 409.

## Los montos: `OrderSummary`

```java
private OrderSummary summarize(Order order) {
    Money subtotal = order.subtotal();
    Money total = order.total(discountPolicy);
    return new OrderSummary(order, subtotal, subtotal.subtract(total), total);
}
```

`OrderSummary` junta el pedido con sus tres montos para que `OrderResponse.from` no tenga que conocer la política de descuento. Ejemplo con María (VIP, 10 %):

| | |
|---|---|
| 1 × KB-001 | 199.90 |
| 2 × MS-002 | 159.80 |
| **Subtotal** | **359.70** |
| Descuento VIP (10 %) | 35.97 |
| **Total** | **323.73** |

## `DiscountConfig`: `@Configuration` + `@Bean`

`CustomerTypeDiscount` es del Módulo 1 y **no tiene anotaciones de Spring**. No queremos ensuciarla con `@Component`. ¿Cómo la convertimos en bean?

```java
@Configuration
public class DiscountConfig {

    @Bean
    public DiscountPolicy discountPolicy() {
        return new CustomerTypeDiscount();
    }
}
```

| | `@Component` / `@Service` / `@Repository` | `@Bean` |
|---|---|---|
| Dónde va | Sobre la **clase** | Sobre un **método** dentro de una clase `@Configuration` |
| Quién crea el objeto | Spring, con el constructor | Tú, en el método |
| Cuándo se usa | Clases tuyas | Clases que no puedes o no quieres anotar (del dominio, de una librería) o que necesitan armarse con lógica |

Spring ejecuta `discountPolicy()` una vez al arrancar y guarda lo que devuelve. Cambiar la política de todo el servicio (por ejemplo, a `FirstPurchaseDiscount`) es cambiar esa línea.

## `InMemoryOrderRepository` y `ConcurrentHashMap`

```java
private final Map<String, Order> orders = new ConcurrentHashMap<>();
```

El repositorio es un **singleton**: hay un solo objeto para todas las peticiones, y Tomcat atiende cada petición en un hilo distinto. Si dos clientes crean un pedido al mismo tiempo, dos hilos escriben en el mismo mapa. Un `HashMap` puede corromperse con escrituras simultáneas; un `ConcurrentHashMap` está hecho para eso.

> `ConcurrentHashMap` protege **el mapa**, no al `Order` de adentro. Dos peticiones que confirman y cancelan el mismo pedido a la vez podrían pisarse. En la sesión 6 eso lo resuelven la base de datos y `@Transactional`.
