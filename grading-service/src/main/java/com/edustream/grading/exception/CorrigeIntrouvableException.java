package com.edustream.grading.exception;

public class CorrigeIntrouvableException extends RuntimeException {
    public CorrigeIntrouvableException(Long examenId) {
        super("Aucun corrigé pour l'examen " + examenId);
    }
}
