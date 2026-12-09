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
 * Adaptador de persistencia EN MEMORIA.
 *
 * Reutiliza lo que construimos en la sesión 3: CatalogLoader lee el CSV y ProductCatalog
 * guarda los productos en un Map. Aquí solo lo "enchufamos" al puerto ProductRepository.
 *
 * @Repository: es un bean de Spring que representa acceso a datos.
 * El nombre del archivo CSV viene de application.yml (orders.catalog.file).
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
}
