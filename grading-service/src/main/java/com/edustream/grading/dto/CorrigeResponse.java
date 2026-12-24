package com.edustream.grading.dto;

import com.edustream.grading.domain.Corrige;
import java.math.BigDecimal;
import java.util.List;

public record CorrigeResponse(Long examenId, BigDecimal totalPoints, List<Ligne> questions) {

    public record Ligne(Long questionId, String bonneReponse, BigDecimal points) { }

    public static CorrigeResponse from(Long examenId, List<Corrige> corrige) {
        List<Ligne> lignes = corrige.stream()
                .map(c -> new Ligne(c.getQuestionId(), c.getBonneReponse(), c.getPoints())).toList();
        BigDecimal total = corrige.stream().map(Corrige::getPoints).reduce(BigDecimal.ZERO, BigDecimal::add);
        return new CorrigeResponse(examenId, total, lignes);
    }
}
