package com.edustream.exam.exception;

public class ExamenIntrouvableException extends RuntimeException {
    public ExamenIntrouvableException(Long id) {
        super("Examen introuvable : " + id);
    }
}
