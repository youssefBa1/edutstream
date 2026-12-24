package com.edustream.notification.exception;

import com.edustream.notification.dto.ErreurResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

/** Traduit les erreurs de requête en réponses HTTP. */
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErreurResponse> illisible(MethodArgumentTypeMismatchException e) {
        return reponse(HttpStatus.BAD_REQUEST, "Paramètre invalide : " + e.getName());
    }

    private ResponseEntity<ErreurResponse> reponse(HttpStatus statut, String message) {
        return ResponseEntity.status(statut).body(new ErreurResponse(statut.value(), message));
    }
}
