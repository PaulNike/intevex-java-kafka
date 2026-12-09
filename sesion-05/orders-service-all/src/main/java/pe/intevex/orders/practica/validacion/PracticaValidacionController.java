package pe.intevex.orders.practica.validacion;

import jakarta.validation.Valid;
import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pe.intevex.orders.infrastructure.web.dto.CreateOrderRequest;
import pe.intevex.orders.infrastructure.web.dto.CreateProductRequest;

/**
 * Práctica: qué hace (y qué no hace) @Valid. Todos los endpoints devuelven lo que recibieron.
 *
 *  1. /sin-valid   → mismo DTO, sin @Valid: las anotaciones NO se revisan y pasan datos inválidos.
 *  2. /con-valid   → con @Valid: Spring responde 400 antes de entrar al método.
 *  3. /lista-sin-valid-interno → la lista se valida (no vacía) pero NO cada ítem de adentro.
 *  4. /lista-con-valid-interno → con List<@Valid OrderItemRequest>: también se valida cada ítem.
 */
@RestController
@RequestMapping("/practica/validacion")
@Profile("practica")
public class PracticaValidacionController {

    @PostMapping("/sin-valid")
    public CreateProductRequest sinValid(@RequestBody CreateProductRequest request) {
        return request;
    }

    @PostMapping("/con-valid")
    public CreateProductRequest conValid(@Valid @RequestBody CreateProductRequest request) {
        return request;
    }

    @PostMapping("/lista-sin-valid-interno")
    public PedidoSinValidInterno listaSinValidInterno(@Valid @RequestBody PedidoSinValidInterno request) {
        return request;
    }

    @PostMapping("/lista-con-valid-interno")
    public CreateOrderRequest listaConValidInterno(@Valid @RequestBody CreateOrderRequest request) {
        return request;
    }
}
