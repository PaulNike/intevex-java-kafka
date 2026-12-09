package pe.intevex.orders;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Punto de entrada del servicio de pedidos.
 *
 * @SpringBootApplication activa tres cosas:
 *  - la configuración automática de Spring Boot (Tomcat, Jackson, Actuator...),
 *  - el escaneo de componentes desde este paquete hacia abajo (@Service, @Repository, @RestController),
 *  - y marca esta clase como fuente de configuración.
 *
 * Por eso esta clase vive en pe.intevex.orders: todo lo que esté debajo se detecta solo.
 */
@SpringBootApplication
public class OrdersServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(OrdersServiceApplication.class, args);
    }
}
