package com.edustream.exam.dto;

import com.edustream.exam.domain.Examen;
import java.time.LocalDateTime;
import java.util.List;

public record ExamenResponse(Long id, Long coursId, String titre, LocalDateTime dateDebut,
                             LocalDateTime dateFin, List<QuestionResponse> questions) {
    public static ExamenResponse from(Examen e) {
        return new ExamenResponse(e.getId(), e.getCoursId(), e.getTitre(), e.getDateDebut(), e.getDateFin(),
                e.getQuestions().stream().map(QuestionResponse::from).toList());
    }
}
