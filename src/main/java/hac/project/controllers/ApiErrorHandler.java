package hac.project.controllers;

import jakarta.persistence.EntityNotFoundException;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.NoHandlerFoundException;

import java.util.Map;

/**
 * Global error handler for REST controllers.
 * Handles common exceptions and returns appropriate HTTP responses
 * in a consistent JSON format.
 */
@RestControllerAdvice
public class ApiErrorHandler {

    /**
     * Handles {@link IllegalStateException} and returns HTTP 409.
     * This typically indicates a logical conflict in the application state.
     *
     * @param ex the exception
     * @return a response with HTTP 409 and error message
     */
    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<?> handleIllegalState(IllegalStateException ex) {
        return ResponseEntity.status(409).body(Map.of("error", ex.getMessage()));
    }

    /**
     * Handles {@link IllegalArgumentException} and returns HTTP 400.
     * Typically used for invalid arguments passed to a method.
     *
     * @param ex the exception
     * @return a response with HTTP 400 and error message
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<?> handleIllegalArgument(IllegalArgumentException ex) {
        return ResponseEntity.badRequest().body(Map.of("error", ex.getMessage()));
    }

    /**
     * Handles {@link EntityNotFoundException} and returns HTTP 404.
     * Used when a requested entity is not found in the database.
     *
     * @param ex the exception
     * @return a response with HTTP 404 and error message
     */
    @ExceptionHandler(EntityNotFoundException.class)
    public ResponseEntity<?> handleEntityNotFound(EntityNotFoundException ex) {
        return ResponseEntity.status(404).body(Map.of("error", ex.getMessage()));
    }

    /**
     * Handles {@link AccessDeniedException} and returns HTTP 403.
     * Used when a user tries to access a resource without permission.
     *
     * @param ex the exception
     * @return a response with HTTP 403 and a generic error message
     */
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<?> handleAccessDenied(AccessDeniedException ex) {
        return ResponseEntity.status(403).body(Map.of("error", "אין לך הרשאה לביצוע הפעולה"));
    }

    /**
     * Handles {@link MethodArgumentNotValidException} and returns HTTP 400.
     * Used for validation errors in request body or parameters.
     *
     * @param ex the exception
     * @return a response with HTTP 400 and list of field validation errors
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<?> handleValidation(MethodArgumentNotValidException ex) {
        var errors = ex.getBindingResult().getFieldErrors().stream()
                .map(err -> err.getField() + ": " + err.getDefaultMessage())
                .toList();
        return ResponseEntity.badRequest().body(Map.of("error", errors));
    }

    /**
     * Handles {@link HttpRequestMethodNotSupportedException} and returns HTTP 405.
     * Triggered when an unsupported HTTP method is used.
     *
     * @param ex the exception
     * @return a response with HTTP 405 and a generic error message
     */
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<?> handleMethodNotAllowed(HttpRequestMethodNotSupportedException ex) {
        return ResponseEntity.status(405).body(Map.of("error", "שיטת הבקשה אינה נתמכת"));
    }

    /**
     * Handles {@link NoHandlerFoundException} and returns HTTP 404.
     * Triggered when a requested path does not exist.
     *
     * @param ex the exception
     * @return a response with HTTP 404 and a generic error message
     */
    @ExceptionHandler(NoHandlerFoundException.class)
    public ResponseEntity<?> handleNotFound(NoHandlerFoundException ex) {
        return ResponseEntity.status(404).body(Map.of("error", "הנתיב אינו קיים"));
    }

    /**
     * Handles any unhandled {@link Exception} and returns HTTP 500.
     * Used as a catch-all for unexpected errors.
     *
     * @param ex the exception
     * @return a response with HTTP 500 and a generic error message
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<?> handleAll(Exception ex) {
        return ResponseEntity.status(500).body(Map.of("error", "שגיאה פנימית בשרת"));
    }
}
