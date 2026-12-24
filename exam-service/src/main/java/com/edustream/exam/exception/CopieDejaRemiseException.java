package com.edustream.exam.exception;

public class CopieDejaRemiseException extends RuntimeException {
    public CopieDejaRemiseException(Long copieId) {
        super("La copie " + copieId + " est déjà remise : elle ne peut plus être modifiée");
    }
}
