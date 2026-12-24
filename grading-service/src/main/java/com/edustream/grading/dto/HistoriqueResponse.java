package com.edustream.grading.dto;

import com.edustream.grading.domain.HistoriqueNote;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record HistoriqueResponse(int revision, BigDecimal ancienneValeur, BigDecimal nouvelleValeur,
                                 String motif, String auteur, LocalDateTime dateModification) {
    public static HistoriqueResponse from(HistoriqueNote h) {
        return new HistoriqueResponse(h.getRevision(), h.getAncienneValeur(), h.getNouvelleValeur(),
                h.getMotif(), h.getAuteur(), h.getDateModification());
    }
}
