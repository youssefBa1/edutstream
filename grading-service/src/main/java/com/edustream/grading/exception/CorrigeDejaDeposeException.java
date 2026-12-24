package com.edustream.grading.exception;

public class CorrigeDejaDeposeException extends RuntimeException {
    public CorrigeDejaDeposeException(Long examenId) {
        super("Le corrigé de l'examen " + examenId + " est déjà déposé");
    }
}
