package pe.intevex.orders.application.port;

import pe.intevex.orders.domain.Product;

import java.util.List;
import java.util.Optional;

/**
 * Puerto de salida para productos.
 * Sesión 5: además de leer, ahora guarda y elimina.
 */
public interface ProductRepository {

    List<Product> findAll();

    Optional<Product> findBySku(String sku);

    boolean existsBySku(String sku);

    /** Crea o reemplaza el producto con ese SKU. */
    void save(Product product);

    void deleteBySku(String sku);
}
