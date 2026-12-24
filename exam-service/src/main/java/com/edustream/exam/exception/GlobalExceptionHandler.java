package com.edustream.exam.exception;

import com.edustream.exam.dto.ErreurResponse;
import java.util.stream.Collectors;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

/** Traduit les exceptions métier et les erreurs de requête en réponses HTTP. */
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler({ExamenIntrouvableException.class, CopieIntrouvableException.class,
            QuestionIntrouvableException.class})
    public ResponseEntity<ErreurResponse> introuvable(RuntimeException e) {
        return reponse(HttpStatus.NOT_FOUND, e.getMessage());
    }

    @ExceptionHandler({EtudiantNonInscritException.class, CopieNonAutoriseeException.class})
    public ResponseEntity<ErreurResponse> interdit(RuntimeException e) {
        return reponse(HttpStatus.FORBIDDEN, e.getMessage());
    }

    @ExceptionHandler({ExamenFermeException.class, CopieDejaRemiseException.class})
    public ResponseEntity<ErreurResponse> conflit(RuntimeException e) {
        return reponse(HttpStatus.CONFLICT, e.getMessage());
    }

    @ExceptionHandler({ReponseInvalideException.class, DatesExamenInvalidesException.class})
    public ResponseEntity<ErreurResponse> metierInvalide(RuntimeException e) {
        return reponse(HttpStatus.BAD_REQUEST, e.getMessage());
    }

    /** Deux requêtes simultanées ont passé la vérification : la contrainte d'unicité de la base tranche. */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErreurResponse> contrainte(DataIntegrityViolationException e) {
        return reponse(HttpStatus.CONFLICT, "Cette donnée existe déjà");
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErreurResponse> invalide(MethodArgumentNotValidException e) {
        String details = e.getBindingResult().getFieldErrors().stream()
                .map(erreur -> erreur.getField() + " : " + erreur.getDefaultMessage())
                .collect(Collectors.joining(", "));
        return reponse(HttpStatus.BAD_REQUEST, "Données invalides — " + details);
    }

    @ExceptionHandler({HttpMessageNotReadableException.class, MethodArgumentTypeMismatchException.class,
            MissingServletRequestParameterException.class})
    public ResponseEntity<ErreurResponse> illisible(Exception e) {
        return reponse(HttpStatus.BAD_REQUEST, "Requête illisible (JSON mal formé, paramètre manquant ou invalide)");
    }

    private ResponseEntity<ErreurResponse> reponse(HttpStatus statut, String message) {
        return ResponseEntity.status(statut).body(new ErreurResponse(statut.value(), message));
    }
}
