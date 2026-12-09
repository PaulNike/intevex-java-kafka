package pe.intevex.orders.infrastructure.web;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import pe.intevex.orders.domain.exception.CustomerNotFoundException;
import pe.intevex.orders.domain.exception.DuplicateSkuException;
import pe.intevex.orders.domain.exception.InsufficientStockException;
import pe.intevex.orders.domain.exception.InvalidOrderStateException;
import pe.intevex.orders.domain.exception.InvalidQuantityException;
import pe.intevex.orders.domain.exception.OrderNotFoundException;
import pe.intevex.orders.domain.exception.ProductNotFoundException;

import java.net.URI;
import java.util.List;
import java.util.Map;

/**
 * Manejador GLOBAL de errores: atrapa las excepciones que salen de CUALQUIER controller
 * y las convierte en una respuesta HTTP con formato ProblemDetail (RFC 9457).
 *
 * Así ningún controller tiene try/catch, y todos los errores de la API se ven igual.
 * Cada excepción del dominio se traduce a UN código HTTP, en un solo lugar.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    /** 404: se buscó algo que no existe. */
    @ExceptionHandler({ProductNotFoundException.class, CustomerNotFoundException.class, OrderNotFoundException.class})
    public ProblemDetail handleNotFound(RuntimeException ex, HttpServletRequest request) {
        return problem(HttpStatus.NOT_FOUND, "Recurso no encontrado", ex.getMessage(), request);
    }

    /** 409: la petición es válida, pero choca con el estado actual del sistema. */
    @ExceptionHandler(DuplicateSkuException.class)
    public ProblemDetail handleDuplicate(DuplicateSkuException ex, HttpServletRequest request) {
        return problem(HttpStatus.CONFLICT, "Producto duplicado", ex.getMessage(), request);
    }

    @ExceptionHandler(InsufficientStockException.class)
    public ProblemDetail handleStock(InsufficientStockException ex, HttpServletRequest request) {
        ProblemDetail problem = problem(HttpStatus.CONFLICT, "Stock insuficiente", ex.getMessage(), request);
        // La excepción trae datos (sesión 3): los pasamos al cliente para que pueda reaccionar.
        problem.setProperty("sku", ex.getSku());
        problem.setProperty("requested", ex.getRequested());
        problem.setProperty("available", ex.getAvailable());
        return problem;
    }

    @ExceptionHandler(InvalidOrderStateException.class)
    public ProblemDetail handleState(InvalidOrderStateException ex, HttpServletRequest request) {
        return problem(HttpStatus.CONFLICT, "Operación no permitida", ex.getMessage(), request);
    }

    /** 400: los datos que mandó el cliente no son válidos para el dominio. */
    @ExceptionHandler({InvalidQuantityException.class, IllegalArgumentException.class})
    public ProblemDetail handleBadRequest(RuntimeException ex, HttpServletRequest request) {
        return problem(HttpStatus.BAD_REQUEST, "Datos inválidos", ex.getMessage(), request);
    }

    /** 400: falló la validación de @Valid. Devolvemos la lista de campos con su mensaje. */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail handleValidation(MethodArgumentNotValidException ex, HttpServletRequest request) {
        List<Map<String, String>> errors = ex.getBindingResult().getFieldErrors().stream()
                .map(error -> Map.of("field", error.getField(), "message", String.valueOf(error.getDefaultMessage())))
                .toList();
        ProblemDetail problem = problem(HttpStatus.BAD_REQUEST, "Datos inválidos",
                "La petición tiene " + errors.size() + " error(es)", request);
        problem.setProperty("errors", errors);
        return problem;
    }

    /** 400: el body no es un JSON válido (una coma de más, un texto donde va un número...). */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ProblemDetail handleUnreadable(HttpMessageNotReadableException ex, HttpServletRequest request) {
        return problem(HttpStatus.BAD_REQUEST, "Cuerpo de la petición inválido",
                "El JSON enviado no se puede leer", request);
    }

    private ProblemDetail problem(HttpStatus status, String title, String detail, HttpServletRequest request) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, detail);
        problem.setTitle(title);
        problem.setInstance(URI.create(request.getRequestURI()));
        return problem;
    }
}
