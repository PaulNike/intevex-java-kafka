package pe.intevex.orders.application;

import org.springframework.stereotype.Service;
import pe.intevex.orders.application.port.ProductRepository;
import pe.intevex.orders.domain.Product;

import java.util.List;
import java.util.Optional;

/**
 * Casos de uso de productos.
 *
 * @Service: Spring crea UNA instancia (un bean) y la entrega a quien la necesite.
 * La dependencia llega por el constructor (inyección por constructor):
 *  - el campo puede ser final,
 *  - se ve claramente qué necesita la clase,
 *  - y en un test podemos pasarle un repositorio falso sin Spring.
 */
@Service
public class ProductService {

    private final ProductRepository productRepository;

    // Con un solo constructor, Spring lo usa automáticamente: no hace falta @Autowired.
    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public List<Product> findAll() {
        return productRepository.findAll();
    }

    public Optional<Product> findBySku(String sku) {
        return productRepository.findBySku(sku);
    }
}
