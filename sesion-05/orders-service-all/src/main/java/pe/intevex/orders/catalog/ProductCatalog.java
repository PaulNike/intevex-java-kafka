package pe.intevex.orders.catalog;

import pe.intevex.orders.domain.Product;
import pe.intevex.orders.domain.StockLevel;
import pe.intevex.orders.domain.exception.DuplicateSkuException;
import pe.intevex.orders.domain.exception.ProductNotFoundException;

import java.util.Comparator;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Catálogo de productos en memoria.
 *
 * Por qué un Map: buscamos por SKU todo el tiempo. En una List habría que recorrerla entera;
 * en un Map la búsqueda es directa. LinkedHashMap además conserva el orden en que se agregaron.
 *
 * En el Módulo 2 esto se convierte en un repositorio (primero en memoria, luego con JPA).
 */
public class ProductCatalog {

    private final Map<String, Product> products = new LinkedHashMap<>();

    /** El SKU único se valida AQUÍ y no en Product: un producto no conoce a los demás. */
    public void add(Product product) {
        if (products.containsKey(product.getSku())) {
            throw new DuplicateSkuException(product.getSku());
        }
        products.put(product.getSku(), product);
    }

    /**
     * Sesión 5: guarda o reemplaza un producto (lo usa el repositorio para crear y actualizar).
     * El SKU único lo valida ProductService antes de llegar aquí.
     */
    public void save(Product product) {
        products.put(product.getSku(), product);
    }

    /** Sesión 5: elimina un producto por SKU. */
    public void remove(String sku) {
        products.remove(sku);
    }

    /** Puede no existir: lo decimos en el tipo de retorno, no con null. */
    public Optional<Product> findBySku(String sku) {
        return Optional.ofNullable(products.get(sku));
    }

    /** Cuando el producto TIENE que existir: si no está, es un error de dominio. */
    public Product getBySku(String sku) {
        return findBySku(sku).orElseThrow(() -> new ProductNotFoundException(sku));
    }

    /** Copia de solo lectura: nadie modifica el catálogo por fuera de add(). */
    public List<Product> findAll() {
        return List.copyOf(products.values());
    }

    public int size() {
        return products.size();
    }

    // ---------------- Streams sobre el catálogo (bloque 4) ----------------

    /** filter: solo los que tienen stock. */
    public List<Product> findInStock() {
        return products.values().stream()
                .filter(p -> p.getStock() > 0)
                .toList();
    }

    /** sorted + map: nombres del más barato al más caro. */
    public List<String> namesByPrice() {
        return products.values().stream()
                .sorted(Comparator.comparing(p -> p.getPrice().amount()))
                .map(Product::getName)
                .toList();
    }

    /** groupingBy en un EnumMap: SKUs agrupados por nivel de stock. */
    public Map<StockLevel, List<String>> skusByStockLevel() {
        return products.values().stream()
                .collect(Collectors.groupingBy(
                        p -> StockLevel.of(p.getStock()),
                        () -> new EnumMap<>(StockLevel.class),
                        Collectors.mapping(Product::getSku, Collectors.toList())));
    }
}
