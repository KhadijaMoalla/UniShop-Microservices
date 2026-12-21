package tn.unishop.customer.exception;

import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> gererIllegalArgument(
            IllegalArgumentException e) {

        String message = (e.getMessage() == null || e.getMessage().isBlank())
                ? "Requête invalide."
                : e.getMessage();

        return ResponseEntity.badRequest().body(Map.of("erreur", message));
    }

    @ExceptionHandler({
            HttpMessageNotReadableException.class,
            MethodArgumentTypeMismatchException.class
    })
    public ResponseEntity<Map<String, String>> gererRequeteInvalide(Exception e) {
        return ResponseEntity.badRequest()
                .body(Map.of("erreur", "Données ou paramètres invalides."));
    }

    @ExceptionHandler(DataAccessException.class)
    public ResponseEntity<Map<String, String>> gererErreurBase(
            DataAccessException e) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("erreur", "Erreur lors de l'accès à la base de données."));
    }
}
