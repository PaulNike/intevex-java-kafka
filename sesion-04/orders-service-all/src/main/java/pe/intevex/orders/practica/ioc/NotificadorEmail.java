package pe.intevex.orders.practica.ioc;

import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

/** @Primary: si hay varias implementaciones y nadie dice cuál, Spring usa esta. */
@Component
@Primary
@Profile("practica")
public class NotificadorEmail implements Notificador {

    @Override
    public String enviar(String mensaje) {
        return "[EMAIL] " + mensaje;
    }
}
