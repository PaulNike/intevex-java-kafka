package pe.intevex.orders.infrastructure.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import pe.intevex.orders.discount.CustomerTypeDiscount;
import pe.intevex.orders.discount.DiscountPolicy;

/**
 * CustomerTypeDiscount es una clase del Módulo 1: no tiene @Component ni ninguna anotación de Spring,
 * y queremos que siga así. ¿Cómo la convertimos en un bean? Con un método @Bean dentro de una clase @Configuration.
 *
 * Spring ejecuta este método una vez al arrancar y guarda lo que devuelve como bean.
 * Cambiar la política de descuento de todo el servicio es cambiar esta línea.
 */
@Configuration
public class DiscountConfig {

    @Bean
    public DiscountPolicy discountPolicy() {
        return new CustomerTypeDiscount();
    }
}
