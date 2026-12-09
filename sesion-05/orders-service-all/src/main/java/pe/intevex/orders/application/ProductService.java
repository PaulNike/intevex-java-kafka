package pe.intevex.orders.application;

import org.springframework.stereotype.Service;
import pe.intevex.orders.application.port.ProductRepository;
import pe.intevex.orders.domain.Money;
import pe.intevex.orders.domain.Product;
import pe.intevex.orders.domain.exception.DuplicateSkuException;
import pe.intevex.orders.domain.exception.ProductNotFoundException;

import java.math.BigDecimal;
import java.util.List;

/**
 * Casos de uso de productos.
 *
 * Sesión 5: ya no devolvemos Optional al controller. Si el producto no existe,
 * lanzamos ProductNotFoundException y el GlobalExceptionHandler la convierte en un 404.
 */
@Service
public class ProductService {

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public List<Product> findAll() {
        return productRepository.findAll();
    }

    /** El producto TIENE que existir: si no, es un error del negocio (404). */
    public Product getBySku(String sku) {
        return productRepository.findBySku(sku)
                .orElseThrow(() -> new ProductNotFoundException(sku));
    }

    /** El SKU único se valida aquí: un producto no conoce a los demás, el servicio sí puede preguntar. */
    public Product create(String sku, String name, BigDecimal price, int stock) {
        if (productRepository.existsBySku(sku)) {
            throw new DuplicateSkuException(sku);
        }
        Product product = new Product(sku, name, Money.soles(price), stock);
        productRepository.save(product);
        return product;
    }

    /**
     * Product no tiene setters (protege sus reglas). Para "actualizar" creamos un Product nuevo
     * con el mismo SKU y reemplazamos el anterior. Su constructor vuelve a validar todo.
     */
    public Product update(String sku, String name, BigDecimal price, int stock) {
        getBySku(sku);
        Product updated = new Product(sku, name, Money.soles(price), stock);
        productRepository.save(updated);
        return updated;
    }

    public void delete(String sku) {
        getBySku(sku);
        productRepository.deleteBySku(sku);
    }
}
