package hac.project.controllers;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.NoHandlerFoundException;

/**
 * Global exception handler for MVC controllers.
 * Handles standard HTTP errors and directs users to appropriate error pages.
 */
@ControllerAdvice
public class GlobalExceptionHandler {

    /**
     * Handles {@link IllegalArgumentException} and returns a 400 Bad Request page.
     *
     * @param ex the thrown exception
     * @param model the model to populate error details
     * @return the name of the error view
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public String handleBadRequest(Exception ex, Model model) {
        model.addAttribute("errorCode", 400);
        model.addAttribute("errorMessage", "בקשה שגויה");
        return "error";
    }

    /**
     * Handles {@link SecurityException} and returns a 401 Unauthorized page.
     *
     * @param ex the thrown exception
     * @param model the model to populate error details
     * @return the name of the error view
     */
    @ExceptionHandler(SecurityException.class)
    public String handleUnauthorized(Exception ex, Model model) {
        model.addAttribute("errorCode", 401);
        model.addAttribute("errorMessage", "אין הרשאה לגשת למשאב זה");
        return "error";
    }

    /**
     * Handles {@link AccessDeniedException} and returns a 403 Forbidden page.
     * This method redirects to a dedicated 403 error HTML view.
     *
     * @param ex the thrown exception
     * @param model the model (not used here but required for signature)
     * @return the name of the 403 view
     */
    @ExceptionHandler(AccessDeniedException.class)
    public String handleAccessDenied(Exception ex, Model model) {
        return "403";
    }

    /**
     * Handles {@link NoHandlerFoundException} and returns a 404 Not Found page.
     *
     * @param ex the thrown exception
     * @param model the model to populate error details
     * @return the name of the error view
     */
    @ExceptionHandler(NoHandlerFoundException.class)
    public String handle404(NoHandlerFoundException ex, Model model) {
        model.addAttribute("errorCode", 404);
        model.addAttribute("errorMessage", "העמוד לא נמצא");
        return "error";
    }

    /**
     * Handles any general {@link Exception} and returns a 500 Internal Server Error page.
     *
     * @param ex the thrown exception
     * @param model the model to populate error details
     * @return the name of the error view
     */
    @ExceptionHandler(Exception.class)
    public String handleServerError(Exception ex, Model model) {
        model.addAttribute("errorCode", 500);
        model.addAttribute("errorMessage", "שגיאה פנימית בשרת");
        return "error";
    }

    /**
     * Handles {@link UnsupportedOperationException} and returns a 501 Not Implemented page.
     *
     * @param ex the thrown exception
     * @param model the model to populate error details
     * @return the name of the error view
     */
    @ExceptionHandler(UnsupportedOperationException.class)
    public String handleNotImplemented(Exception ex, Model model) {
        model.addAttribute("errorCode", 501);
        model.addAttribute("errorMessage", "הפעולה אינה נתמכת");
        return "error";
    }
}
