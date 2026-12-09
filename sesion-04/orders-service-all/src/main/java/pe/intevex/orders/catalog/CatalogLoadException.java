package pe.intevex.orders.catalog;

/**
 * Error TÉCNICO al cargar el catálogo (archivo que no existe, línea mal escrita...).
 *
 * No extiende DomainException a propósito: no es una regla del negocio rota,
 * es un problema de infraestructura. Separar ambos tipos ayuda a responder distinto
 * (en el Módulo 2: un 400/409 para el dominio, un 500 para lo técnico).
 */
public class CatalogLoadException extends RuntimeException {

    public CatalogLoadException(String message, Throwable cause) {
        super(message, cause);
    }
}
