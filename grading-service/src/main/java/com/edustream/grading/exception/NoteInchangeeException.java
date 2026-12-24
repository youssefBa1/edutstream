package com.edustream.grading.exception;

public class NoteInchangeeException extends RuntimeException {
    public NoteInchangeeException(Long id, java.math.BigDecimal valeur) {
        super("La note " + id + " vaut déjà " + valeur);
    }
}
