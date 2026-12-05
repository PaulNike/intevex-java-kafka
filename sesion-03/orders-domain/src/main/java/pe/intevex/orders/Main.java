package pe.intevex.orders;

import pe.intevex.orders.catalog.CatalogLoadException;
import pe.intevex.orders.catalog.CatalogLoader;
import pe.intevex.orders.catalog.ProductCatalog;
import pe.intevex.orders.discount.CustomerTypeDiscount;
import pe.intevex.orders.discount.DiscountPolicy;
import pe.intevex.orders.discount.FirstPurchaseDiscount;
import pe.intevex.orders.discount.NoDiscount;
import pe.intevex.orders.discount.PercentageDiscount;
import pe.intevex.orders.domain.Customer;
import pe.intevex.orders.domain.CustomerType;
import pe.intevex.orders.domain.Order;
import pe.intevex.orders.domain.Product;
import pe.intevex.orders.domain.exception.DomainException;
import pe.intevex.orders.domain.exception.DuplicateSkuException;
import pe.intevex.orders.domain.exception.InsufficientStockException;
import pe.intevex.orders.domain.exception.InvalidOrderStateException;
import pe.intevex.orders.domain.exception.ProductNotFoundException;
import pe.intevex.orders.payment.BankTransfer;
import pe.intevex.orders.payment.Card;
import pe.intevex.orders.payment.PaymentDescriber;
import pe.intevex.orders.payment.PaymentMethod;
import pe.intevex.orders.payment.Yape;

import java.math.BigDecimal;
import java.util.List;

/** Demo del dominio de pedidos al cierre del Módulo 1. */
public class Main {

    public static void main(String[] args) {
        System.out.println("=== 1. Catálogo cargado desde productos.csv ===");
        ProductCatalog catalog = CatalogLoader.fromResource("productos.csv");
        catalog.findAll().forEach(p -> System.out.println("  " + p));

        System.out.println("\n=== 2. Optional: buscar por SKU ===");
        System.out.println("  KB-001 -> " + catalog.findBySku("KB-001").map(Product::getName).orElse("No encontrado"));
        System.out.println("  XX-999 -> " + catalog.findBySku("XX-999").map(Product::getName).orElse("No encontrado"));
        try {
            catalog.getBySku("XX-999");
        } catch (ProductNotFoundException e) {
            System.out.println("  getBySku: " + e.getMessage());
        }
        try {
            catalog.add(Product.of("KB-001", "Otro teclado", "99.90", 1));
        } catch (DuplicateSkuException e) {
            System.out.println("  add: " + e.getMessage());
        }

        var teclado = catalog.getBySku("KB-001");
        var mouse = catalog.getBySku("MS-002");
        var monitor = catalog.getBySku("MN-003");
        var maria = new Customer("C-1", "María Rojas", "maria@correo.com", CustomerType.VIP);
        var juan = new Customer("C-2", "Juan Pérez", "juan@correo.com", CustomerType.NEW);

        System.out.println("\n=== 3. Excepciones de dominio ===");
        var pedido = new Order(maria);
        pedido.addItem(teclado, 1);
        pedido.addItem(mouse, 2);
        try {
            pedido.addItem(mouse, 5);
        } catch (InsufficientStockException e) {
            System.out.println("  " + e.getMessage() + " (faltan " + (e.getRequested() - e.getAvailable()) + ")");
        }
        pedido.confirm();
        try {
            pedido.addItem(monitor, 1);
        } catch (InvalidOrderStateException e) {
            System.out.println("  " + e.getMessage());
        }
        pedido.markAsPaid();
        try {
            pedido.cancel();
        } catch (DomainException e) {
            // Capturar la clase base atrapa cualquier error de negocio.
            System.out.println("  " + e.getClass().getSimpleName() + ": " + e.getMessage());
        }
        System.out.println("  " + pedido.getStatus() + " | subtotal " + pedido.subtotal());

        System.out.println("\n=== 4. Streams sobre el catálogo ===");
        System.out.println("  Con stock: " + catalog.findInStock().stream().map(Product::getSku).toList());
        System.out.println("  Por precio: " + catalog.namesByPrice());
        System.out.println("  Por nivel de stock: " + catalog.skusByStockLevel());

        System.out.println("\n=== 5. Descuentos (sesión 2) ===");
        List<DiscountPolicy> politicas = List.of(
                new NoDiscount(),
                new PercentageDiscount(new BigDecimal("0.15")),
                new CustomerTypeDiscount(),
                new FirstPurchaseDiscount());
        politicas.forEach(p -> System.out.println("  " + p.getClass().getSimpleName() + " -> total " + pedido.total(p)));
        var pedidoJuan = new Order(juan);
        pedidoJuan.addItem(teclado, 1);
        System.out.println("  Primera compra de Juan: " + pedidoJuan.subtotal() + " -> " + pedidoJuan.total(new FirstPurchaseDiscount()));

        System.out.println("\n=== 6. Medios de pago (sesión 2) ===");
        List<PaymentMethod> medios = List.of(
                new Card("Visa", "4321"),
                new Yape("987654321"),
                new BankTransfer("BCP", "00123456"));
        medios.forEach(m -> System.out.println("  " + PaymentDescriber.describe(m) + " | comisión " + PaymentDescriber.commission(m, pedido.subtotal())));

        System.out.println("\n=== 7. Error técnico (checked envuelta en unchecked) ===");
        try {
            CatalogLoader.fromResource("no-existe.csv");
        } catch (CatalogLoadException e) {
            System.out.println("  " + e.getMessage());
            System.out.println("  Causa: " + e.getCause().getClass().getSimpleName() + " - " + e.getCause().getMessage());
        }
    }
}
