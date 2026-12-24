package com.edustream.course.exception;

public class DejaInscritException extends RuntimeException {
    public DejaInscritException(Long etudiantId, Long coursId) {
        super("L'étudiant " + etudiantId + " est déjà inscrit au cours " + coursId);
    }
}
