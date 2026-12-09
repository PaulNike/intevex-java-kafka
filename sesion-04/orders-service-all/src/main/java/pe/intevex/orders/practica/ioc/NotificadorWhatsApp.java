package pe.intevex.orders.practica.ioc;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

/** Segunda implementación. Se pide por nombre con @Qualifier("notificadorWhatsApp"). */
@Component
@Profile("practica")
public class NotificadorWhatsApp implements Notificador {

    @Override
    public String enviar(String mensaje) {
        return "[WHATSAPP] " + mensaje;
    }
}
