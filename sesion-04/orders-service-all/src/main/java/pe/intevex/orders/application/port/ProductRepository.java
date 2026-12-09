package pe.intevex.orders.application.port;

import pe.intevex.orders.domain.Product;

import java.util.List;
import java.util.Optional;

/**
 * Puerto de salida: lo que la aplicación necesita para guardar y buscar productos.
 *
 * Es una interfaz a propósito. Hoy la implementa un repositorio en memoria;
 * en la sesión 6 la implementará uno con JPA y PostgreSQL. ProductService no se entera del cambio.
 */
public interface ProductRepository {

    List<Product> findAll();

    Optional<Product> findBySku(String sku);
}
