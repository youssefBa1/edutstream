package com.edustream.grading.exception;

public class QuestionEnDoubleException extends RuntimeException {
    public QuestionEnDoubleException(Long questionId) {
        super("La question " + questionId + " apparaît deux fois dans le corrigé");
    }
}
