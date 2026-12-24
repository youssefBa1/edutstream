package com.edustream.grading.exception;

public class AucuneNoteException extends RuntimeException {
    public AucuneNoteException(Long examenId) {
        super("Aucune note pour l'examen " + examenId + " : aucune copie n'est encore corrigée");
    }
}
