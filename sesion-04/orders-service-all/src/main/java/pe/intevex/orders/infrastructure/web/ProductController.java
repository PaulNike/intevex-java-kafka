package pe.intevex.orders.infrastructure.web;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pe.intevex.orders.application.ProductService;
import pe.intevex.orders.infrastructure.web.dto.ProductResponse;

import java.util.List;

/**
 * Adaptador web: traduce HTTP a llamadas a la aplicación y el resultado a JSON.
 *
 * El controller NO tiene reglas de negocio: recibe, delega en el servicio y responde.
 */
@RestController
@RequestMapping("/products")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    /** GET /products → 200 con la lista de productos. */
    @GetMapping
    public List<ProductResponse> findAll() {
        return productService.findAll().stream()
                .map(ProductResponse::from)
                .toList();
    }

    /**
     * GET /products/{sku} → 200 con el producto, o 404 si no existe.
     *
     * ResponseEntity.of(Optional): si hay valor responde 200 con el cuerpo; si está vacío, 404.
     * En la sesión 5 cambiamos esto por un manejador global de errores (@RestControllerAdvice).
     */
    @GetMapping("/{sku}")
    public ResponseEntity<ProductResponse> findBySku(@PathVariable String sku) {
        return ResponseEntity.of(productService.findBySku(sku).map(ProductResponse::from));
    }
}
