package pe.intevex.orders.catalog;

import pe.intevex.orders.domain.Product;

import java.io.BufferedReader;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

/**
 * Carga el catálogo desde un CSV dentro de src/main/resources.
 * Aquí vemos las excepciones CHECKED en un caso real: leer un archivo puede fallar
 * y Java nos OBLIGA a decidir qué hacer (capturar o declarar con throws).
 *
 * Formato (separador ; porque el nombre "Monitor 27"" lleva comillas):
 *   sku;nombre;precio;stock
 */
public final class CatalogLoader {

    private CatalogLoader() {
    }

    /**
     * Punto de entrada. Traduce la IOException (checked) a CatalogLoadException (unchecked)
     * conservando la causa: quien llama no se llena de try/catch y no se pierde información.
     */
    public static ProductCatalog fromResource(String resourceName) {
        try {
            return load(resourceName);
        } catch (IOException e) {
            throw new CatalogLoadException("No se pudo cargar el catálogo '" + resourceName + "'", e);
        }
    }

    /** "throws IOException": este método no sabe qué hacer si falla, así que se lo avisa a quien llama. */
    private static ProductCatalog load(String resourceName) throws IOException {
        InputStream input = CatalogLoader.class.getResourceAsStream("/" + resourceName);
        if (input == null) {
            throw new FileNotFoundException("No existe el recurso " + resourceName);
        }
        // try-with-resources: el reader se cierra SIEMPRE, aunque haya una excepción en medio.
        try (var reader = new BufferedReader(new InputStreamReader(input, StandardCharsets.UTF_8))) {
            var catalog = new ProductCatalog();
            reader.readLine(); // saltamos el encabezado
            String line;
            int lineNumber = 1;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (!line.isBlank()) {
                    catalog.add(parseLine(line, lineNumber));
                }
            }
            return catalog;
        }
    }

    private static Product parseLine(String line, int lineNumber) {
        String[] parts = line.split(";");
        if (parts.length != 4) {
            throw new CatalogLoadException("Línea " + lineNumber + " inválida: se esperaban 4 columnas en '" + line + "'", null);
        }
        try {
            return Product.of(parts[0].trim(), parts[1].trim(), parts[2].trim(), Integer.parseInt(parts[3].trim()));
        } catch (NumberFormatException e) {
            throw new CatalogLoadException("Línea " + lineNumber + " inválida: número mal escrito en '" + line + "'", e);
        }
    }
}
