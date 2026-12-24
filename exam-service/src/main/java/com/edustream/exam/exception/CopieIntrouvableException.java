package com.edustream.exam.exception;

public class CopieIntrouvableException extends RuntimeException {
    public CopieIntrouvableException(Long id) {
        super("Copie introuvable : " + id);
    }
}
