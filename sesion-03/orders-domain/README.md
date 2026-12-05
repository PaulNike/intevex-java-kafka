# orders-domain · Servicio de pedidos

**Java y Microservicios con Kafka · Intevex Academy · Entregable del Módulo 1 (Fundamentos de Java)**

Modelo de dominio de un sistema de pedidos en Java 21 puro: productos, clientes, pedidos, dinero, descuentos y medios de pago, con sus reglas de negocio protegidas dentro del dominio.

En el Módulo 2 este proyecto se convierte en `orders-service`, una API REST con Spring Boot. El paquete `domain` se reutiliza tal cual.

---

## Requisitos

- JDK 21
- Maven 3.9+

## Cómo ejecutar

```bash
mvn clean verify          # compila y verifica
mvn compile exec:java     # ejecuta la demo (pe.intevex.orders.Main)
```

---

## Estructura

```
orders-domain/
├── pom.xml
└── src/main/
    ├── java/pe/intevex/orders/
    │   ├── Main.java                  demo de todo el dominio
    │   ├── domain/
    │   │   ├── Product                entidad · igualdad por SKU · precio en Money
    │   │   ├── Customer               entidad · igualdad por id
    │   │   ├── CustomerType           enum NEW, FREQUENT, VIP · discountRate()
    │   │   ├── Money                  record inmutable · BigDecimal a 2 decimales HALF_UP
    │   │   ├── OrderItem              record · copia el precio al momento de la compra
    │   │   ├── OrderStatus            enum · canTransitionTo()
    │   │   ├── StockLevel             enum OUT_OF_STOCK, LOW, AVAILABLE
    │   │   ├── Order                  entidad · addItem, subtotal, total, confirm, markAsPaid, cancel
    │   │   └── exception/             errores de negocio (ver abajo)
    │   ├── catalog/
    │   │   ├── ProductCatalog         catálogo en memoria · búsqueda por SKU con Optional
    │   │   ├── CatalogLoader          carga el catálogo desde un CSV
    │   │   └── CatalogLoadException   error técnico de carga
    │   ├── discount/
    │   │   ├── DiscountPolicy         interface: Money discountFor(Order)
    │   │   └── NoDiscount, PercentageDiscount, CustomerTypeDiscount, FirstPurchaseDiscount
    │   └── payment/
    │       ├── PaymentMethod          sealed interface
    │       ├── Card, Yape, BankTransfer   records
    │       └── PaymentDescriber       switch con pattern matching
    └── resources/
        └── productos.csv              catálogo inicial
```

---

## Reglas del dominio

| Regla | Dónde vive |
|---|---|
| El dinero nunca va en `double`: siempre `Money` (BigDecimal, 2 decimales, `HALF_UP`) | `Money` |
| No se operan monedas distintas | `Money.checkSameCurrency` |
| Un producto necesita SKU, nombre, precio > 0 y stock ≥ 0 | constructor de `Product` |
| El SKU es único en el catálogo (no se valida en `Product`: un producto no conoce a los demás) | `ProductCatalog.add` |
| Solo se agregan ítems a un pedido en `CREATED`, con cantidad > 0 y stock suficiente | `Order.addItem` |
| Un pedido vacío no se confirma | `Order.confirm` |
| Las transiciones de estado están controladas | `OrderStatus.canTransitionTo` |
| El total nunca queda negativo | `Order.total` |
| El precio del ítem se congela al comprar | `OrderItem.of` |
| Los ítems se exponen como copia de solo lectura | `Order.getItems` → `List.copyOf` |

### Estados del pedido

```
CREATED --> CONFIRMED --> PAID
   |            |
   +------------+--> CANCELLED
```

`PAID` y `CANCELLED` son estados finales.

---

## Errores

Todos los errores de negocio extienden `DomainException`, que es **unchecked**: el dominio no obliga a nadie a capturarlos y el error sube hasta quien sabe qué responder.

| Excepción | Cuándo | Mensaje de ejemplo |
|---|---|---|
| `InsufficientStockException` | Se pide más que el stock | `Stock insuficiente de Mouse inalámbrico: pediste 5, hay 3` |
| `InvalidQuantityException` | Cantidad ≤ 0 | `la cantidad debe ser mayor a 0 (recibido: -2)` |
| `InvalidOrderStateException` | Operación no permitida en el estado actual | `No se puede pasar de PAID a CANCELLED` |
| `ProductNotFoundException` | SKU inexistente en `getBySku` | `No existe un producto con SKU XX-999` |
| `DuplicateSkuException` | SKU repetido al agregar al catálogo | `Ya existe un producto con SKU KB-001` |

`CatalogLoadException` **no** es de dominio: es un error técnico (archivo inexistente o línea mal escrita). Envuelve la `IOException` original como causa.

---

## Descuentos y medios de pago

| Política | Regla |
|---|---|
| `NoDiscount` | S/ 0 |
| `PercentageDiscount(rate)` | Porcentaje fijo sobre el subtotal |
| `CustomerTypeDiscount` | NEW 0 %, FREQUENT 5 %, VIP 10 % |
| `FirstPurchaseDiscount` | S/ 20 para clientes NEW con compras desde S/ 100 |

| Medio de pago | Descripción | Comisión |
|---|---|---|
| `Card("Visa", "4321")` | `Visa terminada en 4321` | 3.5 % |
| `Yape("987654321")` | `Yape al 987***321` | S/ 0 |
| `BankTransfer("BCP", "00123456")` | `Transferencia BCP \| operación 00123456` | S/ 0 |

---

## Catálogo inicial (`productos.csv`)

| SKU | Producto | Precio | Stock |
|---|---|---|---|
| KB-001 | Teclado mecánico | S/ 199.90 | 15 |
| MS-002 | Mouse inalámbrico | S/ 79.90 | 3 |
| MN-003 | Monitor 27" | S/ 1099.00 | 5 |
| HS-004 | Audífonos gamer | S/ 249.50 | 0 |

---

## Salida de `Main`

```
=== 1. Catálogo cargado desde productos.csv ===
  KB-001 | Teclado mecánico | S/ 199.90 | stock 15
  MS-002 | Mouse inalámbrico | S/ 79.90 | stock 3
  MN-003 | Monitor 27" | S/ 1099.00 | stock 5
  HS-004 | Audífonos gamer | S/ 249.50 | stock 0

=== 2. Optional: buscar por SKU ===
  KB-001 -> Teclado mecánico
  XX-999 -> No encontrado
  getBySku: No existe un producto con SKU XX-999
  add: Ya existe un producto con SKU KB-001

=== 3. Excepciones de dominio ===
  Stock insuficiente de Mouse inalámbrico: pediste 5, hay 3 (faltan 2)
  No se puede modificar un pedido en estado CONFIRMED
  InvalidOrderStateException: No se puede pasar de PAID a CANCELLED
  PAID | subtotal S/ 359.70

=== 4. Streams sobre el catálogo ===
  Con stock: [KB-001, MS-002, MN-003]
  Por precio: [Mouse inalámbrico, Teclado mecánico, Audífonos gamer, Monitor 27"]
  Por nivel de stock: {OUT_OF_STOCK=[HS-004], LOW=[MS-002, MN-003], AVAILABLE=[KB-001]}

=== 5. Descuentos (sesión 2) ===
  NoDiscount -> total S/ 359.70
  PercentageDiscount -> total S/ 305.74
  CustomerTypeDiscount -> total S/ 323.73
  FirstPurchaseDiscount -> total S/ 359.70
  Primera compra de Juan: S/ 199.90 -> S/ 179.90

=== 6. Medios de pago (sesión 2) ===
  Visa terminada en 4321 | comisión S/ 12.59
  Yape al 987***321 | comisión S/ 0.00
  Transferencia BCP | operación 00123456 | comisión S/ 0.00

=== 7. Error técnico (checked envuelta en unchecked) ===
  No se pudo cargar el catálogo 'no-existe.csv'
  Causa: FileNotFoundException - No existe el recurso no-existe.csv
```

---

## Próximo paso · Módulo 2

`orders-domain` → `orders-service` con Spring Boot: el catálogo pasa a ser un repositorio detrás de una interfaz, los casos de uso van a `application` y las excepciones de dominio se traducen a respuestas HTTP con `ProblemDetail`.
