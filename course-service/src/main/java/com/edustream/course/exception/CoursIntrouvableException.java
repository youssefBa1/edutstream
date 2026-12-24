package com.edustream.course.exception;

public class CoursIntrouvableException extends RuntimeException {
    public CoursIntrouvableException(Long id) {
        super("Cours introuvable : " + id);
    }
}
