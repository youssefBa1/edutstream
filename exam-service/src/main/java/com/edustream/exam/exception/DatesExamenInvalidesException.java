package com.edustream.exam.exception;

public class DatesExamenInvalidesException extends RuntimeException {
    public DatesExamenInvalidesException() {
        super("La date de fin doit être après la date de début");
    }
}
