package com.edustream.exam.dto;

import com.edustream.exam.domain.Question;
import java.util.List;

public record QuestionResponse(Long id, int numero, String enonce, List<String> choix) {
    public static QuestionResponse from(Question q) {
        return new QuestionResponse(q.getId(), q.getNumero(), q.getEnonce(), q.listeChoix());
    }
}
