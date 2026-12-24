package com.edustream.grading.exception;

import com.edustream.grading.dto.ErreurResponse;
import java.util.stream.Collectors;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

/** Traduit les exceptions métier et les erreurs de requête en réponses HTTP. */
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler({CorrigeIntrouvableException.class, NoteIntrouvableException.class, AucuneNoteException.class})
    public ResponseEntity<ErreurResponse> introuvable(RuntimeException e) {
        return reponse(HttpStatus.NOT_FOUND, e.getMessage());
    }

    @ExceptionHandler({CorrigeDejaDeposeException.class, NoteInchangeeException.class})
    public ResponseEntity<ErreurResponse> conflit(RuntimeException e) {
        return reponse(HttpStatus.CONFLICT, e.getMessage());
    }

    @ExceptionHandler(QuestionEnDoubleException.class)
    public ResponseEntity<ErreurResponse> metierInvalide(QuestionEnDoubleException e) {
        return reponse(HttpStatus.BAD_REQUEST, e.getMessage());
    }

    /** RabbitMQ n'a pas confirmé l'événement : l'opération a été annulée, l'enseignant peut réessayer. */
    @ExceptionHandler(PublicationEvenementException.class)
    public ResponseEntity<ErreurResponse> indisponible(PublicationEvenementException e) {
        return reponse(HttpStatus.SERVICE_UNAVAILABLE, e.getMessage());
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

    @ExceptionHandler({HttpMessageNotReadableException.class, MethodArgumentTypeMismatchException.class})
    public ResponseEntity<ErreurResponse> illisible(Exception e) {
        return reponse(HttpStatus.BAD_REQUEST, "Requête illisible (JSON mal formé ou paramètre invalide)");
    }

    private ResponseEntity<ErreurResponse> reponse(HttpStatus statut, String message) {
        return ResponseEntity.status(statut).body(new ErreurResponse(statut.value(), message));
    }
}
