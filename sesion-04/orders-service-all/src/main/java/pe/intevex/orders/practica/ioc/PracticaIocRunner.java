package pe.intevex.orders.practica.ioc;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import pe.intevex.orders.application.ProductService;

import java.util.Arrays;

/**
 * Se ejecuta UNA vez al arrancar (CommandLineRunner) y muestra en consola cómo trabaja el contenedor:
 *  1. Qué beans nuestros creó Spring.
 *  2. Que ProductService es un singleton: siempre la misma instancia.
 *  3. Cómo elige Spring entre dos implementaciones (@Primary vs @Qualifier).
 */
@Component
@Profile("practica")
public class PracticaIocRunner implements CommandLineRunner {

    private final ApplicationContext context;
    private final Notificador porDefecto;
    private final Notificador whatsapp;

    public PracticaIocRunner(ApplicationContext context,
                             Notificador porDefecto,
                             @Qualifier("notificadorWhatsApp") Notificador whatsapp) {
        this.context = context;
        this.porDefecto = porDefecto;
        this.whatsapp = whatsapp;
    }

    @Override
    public void run(String... args) {
        System.out.println("\n=== 1. Nuestros beans ===");
        Arrays.stream(context.getBeanDefinitionNames())
                .filter(name -> context.getType(name) != null
                        && context.getType(name).getPackageName().startsWith("pe.intevex"))
                .sorted()
                .forEach(name -> System.out.println("- " + name + " → " + context.getType(name).getSimpleName()));

        System.out.println("\n=== 2. Singleton ===");
        ProductService a = context.getBean(ProductService.class);
        ProductService b = context.getBean(ProductService.class);
        System.out.println("¿Misma instancia? " + (a == b));

        System.out.println("\n=== 3. Varias implementaciones ===");
        System.out.println("Sin @Qualifier (gana @Primary): " + porDefecto.enviar("Pedido confirmado"));
        System.out.println("Con @Qualifier:                 " + whatsapp.enviar("Pedido confirmado"));
    }
}
