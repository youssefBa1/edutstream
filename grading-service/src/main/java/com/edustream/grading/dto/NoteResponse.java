package com.edustream.grading.dto;

import com.edustream.grading.domain.Note;
import com.edustream.grading.domain.StatutNote;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record NoteResponse(Long id, Long copieId, Long examenId, Long etudiantId, BigDecimal valeur,
                           StatutNote statut, int revision, LocalDateTime dateCorrection,
                           LocalDateTime datePublication) {
    public static NoteResponse from(Note n) {
        return new NoteResponse(n.getId(), n.getCopieId(), n.getExamenId(), n.getEtudiantId(), n.getValeur(),
                n.getStatut(), n.getRevision(), n.getDateCorrection(), n.getDatePublication());
    }
}
