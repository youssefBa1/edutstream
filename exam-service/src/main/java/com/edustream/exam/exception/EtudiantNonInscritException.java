package com.edustream.exam.exception;

public class EtudiantNonInscritException extends RuntimeException {
    public EtudiantNonInscritException(Long etudiantId, Long coursId) {
        super("L'étudiant " + etudiantId + " n'est pas inscrit au cours " + coursId);
    }
}
