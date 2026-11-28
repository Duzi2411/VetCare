package bg.softuni.vetcare.exception;

import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@ControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger logger =
            LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(ResourceNotFoundException.class)
    public String handleResourceNotFound(
            ResourceNotFoundException exception,
            HttpServletRequest request,
            Model model
    ) {
        logger.warn("Resource not found at {}: {}",
                request.getRequestURI(), exception.getMessage());

        model.addAttribute("errorMessage", exception.getMessage());

        return "error";
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public String handleIllegalArgument(
            IllegalArgumentException exception,
            HttpServletRequest request,
            Model model
    ) {
        logger.warn("Request error at {}: {}",
                request.getRequestURI(), exception.getMessage());

        model.addAttribute("errorMessage", exception.getMessage());

        return "error";
    }

    @ExceptionHandler(Exception.class)
    public String handleGeneralException(
            Exception exception,
            HttpServletRequest request,
            Model model
    ) {
        logger.error("Unexpected error at {}",
                request.getRequestURI(), exception);

        model.addAttribute(
                "errorMessage",
                "Възникна неочаквана грешка. Моля, опитайте отново."
        );

        return "error";
    }
}