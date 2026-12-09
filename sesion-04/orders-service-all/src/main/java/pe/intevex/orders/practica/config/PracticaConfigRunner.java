package pe.intevex.orders.practica.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

import java.util.Arrays;

/**
 * Práctica de configuración: de dónde sale cada valor.
 * Prueba a cambiar orders.welcome-message en application-practica.yml, o a pasarlo al arrancar:
 *   mvn spring-boot:run -Dspring-boot.run.profiles=practica -Dspring-boot.run.arguments=--orders.welcome-message=Hola
 */
@Component
@Profile("practica")
public class PracticaConfigRunner implements CommandLineRunner {

    private final String welcome;
    private final int port;
    private final Environment environment;

    public PracticaConfigRunner(@Value("${orders.welcome-message:Sin mensaje}") String welcome,
                                @Value("${server.port}") int port,
                                Environment environment) {
        this.welcome = welcome;
        this.port = port;
        this.environment = environment;
    }

    @Override
    public void run(String... args) {
        System.out.println("\n=== 4. Configuración ===");
        System.out.println("Perfiles activos: " + Arrays.toString(environment.getActiveProfiles()));
        System.out.println("Puerto:           " + port);
        System.out.println("Mensaje:          " + welcome);
    }
}
