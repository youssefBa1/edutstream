package com.edustream.course.exception;

public class CodeCoursDejaUtiliseException extends RuntimeException {
    public CodeCoursDejaUtiliseException(String code) {
        super("Le code de cours est déjà utilisé : " + code);
    }
}
