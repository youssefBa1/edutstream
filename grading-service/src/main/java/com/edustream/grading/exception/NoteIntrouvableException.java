package com.edustream.grading.exception;

public class NoteIntrouvableException extends RuntimeException {
    public NoteIntrouvableException(Long id) {
        super("Note introuvable : " + id);
    }
}
