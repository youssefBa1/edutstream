package com.edustream.exam.exception;

public class QuestionIntrouvableException extends RuntimeException {
    public QuestionIntrouvableException(Long questionId, Long examenId) {
        super("La question " + questionId + " n'appartient pas à l'examen " + examenId);
    }
}
