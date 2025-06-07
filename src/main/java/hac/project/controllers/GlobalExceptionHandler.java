package hac.project.controllers;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.NoHandlerFoundException;

@ControllerAdvice
public class GlobalExceptionHandler {

    // 400 - Bad Request
    @ExceptionHandler(IllegalArgumentException.class)
    public String handleBadRequest(Exception ex, Model model) {
        model.addAttribute("errorCode", 400);
        model.addAttribute("errorMessage", "בקשה שגויה");
        return "error";
    }

    // 401 - Unauthorized
    @ExceptionHandler(SecurityException.class)
    public String handleUnauthorized(Exception ex, Model model) {
        model.addAttribute("errorCode", 401);
        model.addAttribute("errorMessage", "אין הרשאה לגשת למשאב זה");
        return "error";
    }

    // 403 - Forbidden → לדף מותאם אישית
    @ExceptionHandler(AccessDeniedException.class)
    public String handleAccessDenied(Exception ex, Model model) {
        return "403"; // דף HTML נפרד
    }

    // 404 - Not Found
    @ExceptionHandler(NoHandlerFoundException.class)
    public String handle404(NoHandlerFoundException ex, Model model) {
        model.addAttribute("errorCode", 404);
        model.addAttribute("errorMessage", "העמוד לא נמצא");
        return "error";
    }

    // 500 - Internal Server Error
    @ExceptionHandler(Exception.class)
    public String handleServerError(Exception ex, Model model) {
        model.addAttribute("errorCode", 500);
        model.addAttribute("errorMessage", "שגיאה פנימית בשרת");
        return "error";
    }

    // 501 - Not Implemented (לא נתמך)
    @ExceptionHandler(UnsupportedOperationException.class)
    public String handleNotImplemented(Exception ex, Model model) {
        model.addAttribute("errorCode", 501);
        model.addAttribute("errorMessage", "הפעולה אינה נתמכת");
        return "error";
    }
}
