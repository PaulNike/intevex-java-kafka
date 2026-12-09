package pe.intevex.orders.infrastructure.web;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pe.intevex.orders.application.ProductService;
import pe.intevex.orders.domain.Product;
import pe.intevex.orders.infrastructure.web.dto.CreateProductRequest;
import pe.intevex.orders.infrastructure.web.dto.ProductResponse;
import pe.intevex.orders.infrastructure.web.dto.UpdateProductRequest;

import java.net.URI;
import java.util.List;

/**
 * CRUD de productos.
 * Sesión 5: el controller ya no decide los errores. Si algo falla, el servicio o el dominio lanzan
 * una excepción y GlobalExceptionHandler arma la respuesta.
 */
@RestController
@RequestMapping("/products")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping
    public List<ProductResponse> findAll() {
        return productService.findAll().stream().map(ProductResponse::from).toList();
    }

    /** Si no existe, ProductService lanza ProductNotFoundException → 404. Ya no hace falta ResponseEntity.of. */
    @GetMapping("/{sku}")
    public ProductResponse findBySku(@PathVariable String sku) {
        return ProductResponse.from(productService.getBySku(sku));
    }

    /** 201 Created + header Location con la URL del producto nuevo. */
    @PostMapping
    public ResponseEntity<ProductResponse> create(@Valid @RequestBody CreateProductRequest request) {
        Product product = productService.create(request.sku(), request.name(), request.price(), request.stock());
        return ResponseEntity
                .created(URI.create("/products/" + product.getSku()))
                .body(ProductResponse.from(product));
    }

    @PutMapping("/{sku}")
    public ProductResponse update(@PathVariable String sku, @Valid @RequestBody UpdateProductRequest request) {
        return ProductResponse.from(productService.update(sku, request.name(), request.price(), request.stock()));
    }

    /** 204 No Content: se borró y no hay nada que devolver. */
    @DeleteMapping("/{sku}")
    public ResponseEntity<Void> delete(@PathVariable String sku) {
        productService.delete(sku);
        return ResponseEntity.noContent().build();
    }
}
