package pe.intevex.orders.practica.ioc;

/** Práctica IoC: una interfaz con dos implementaciones. ¿Cuál inyecta Spring? */
public interface Notificador {

    String enviar(String mensaje);
}
