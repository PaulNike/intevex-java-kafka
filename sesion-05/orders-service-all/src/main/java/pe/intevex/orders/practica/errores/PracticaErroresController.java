package pe.intevex.orders.practica.errores;

import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pe.intevex.orders.domain.exception.ProductNotFoundException;

/**
 * Práctica: el mismo tipo de problema, con y sin manejo de errores.
 *
 *  - /no-manejado lanza una excepción que GlobalExceptionHandler NO conoce:
 *    Spring Boot responde un 500 genérico. El cliente no sabe qué pasó.
 *  - /manejado lanza una excepción del dominio que el handler SÍ conoce:
 *    llega un ProblemDetail con el código correcto y un mensaje claro.
 */
@RestController
@RequestMapping("/practica/errores")
@Profile("practica")
public class PracticaErroresController {

    @GetMapping("/no-manejado")
    public String noManejado() {
        throw new IllegalStateException("Algo falló por dentro");
    }

    @GetMapping("/manejado")
    public String manejado() {
        throw new ProductNotFoundException("XX-999");
    }
}
