package pe.intevex.orders.infrastructure.persistence;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;
import pe.intevex.orders.application.port.ProductRepository;
import pe.intevex.orders.catalog.CatalogLoader;
import pe.intevex.orders.catalog.ProductCatalog;
import pe.intevex.orders.domain.Product;

import java.util.List;
import java.util.Optional;

/**
 * Adaptador de persistencia EN MEMORIA para productos.
 * Carga el catálogo desde el CSV al arrancar; los cambios (crear, actualizar, borrar) viven en memoria
 * y se pierden al reiniciar. En la sesión 6 lo reemplaza un repositorio JPA con PostgreSQL.
 */
@Repository
public class InMemoryProductRepository implements ProductRepository {

    private final ProductCatalog catalog;

    public InMemoryProductRepository(@Value("${orders.catalog.file}") String catalogFile) {
        this.catalog = CatalogLoader.fromResource(catalogFile);
    }

    @Override
    public List<Product> findAll() {
        return catalog.findAll();
    }

    @Override
    public Optional<Product> findBySku(String sku) {
        return catalog.findBySku(sku);
    }

    @Override
    public boolean existsBySku(String sku) {
        return catalog.findBySku(sku).isPresent();
    }

    @Override
    public void save(Product product) {
        catalog.save(product);
    }

    @Override
    public void deleteBySku(String sku) {
        catalog.remove(sku);
    }
}
