package pe.intevex.orders.domain.exception;

/**
 * Base de todos los errores del NEGOCIO (no técnicos).
 *
 * Es unchecked (extiende RuntimeException): quien llama no está obligado a capturarla.
 * Así el dominio queda limpio y el error sube hasta quien sí sabe qué hacer con él
 * (en el Módulo 2 será un @RestControllerAdvice que lo convierte en un 400 o un 409).
 *
 * Es abstracta: nadie lanza "un error de dominio" a secas, siempre uno con nombre propio.
 */
public abstract class DomainException extends RuntimeException {

    protected DomainException(String message) {
        super(message);
    }
}
