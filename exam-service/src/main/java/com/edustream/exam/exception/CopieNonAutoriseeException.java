package com.edustream.exam.exception;

public class CopieNonAutoriseeException extends RuntimeException {
    public CopieNonAutoriseeException(Long copieId, Long etudiantId) {
        super("La copie " + copieId + " n'appartient pas à l'étudiant " + etudiantId);
    }
}
