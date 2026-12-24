package com.edustream.course.dto;

import com.edustream.course.domain.Inscription;
import java.time.LocalDateTime;

public record InscriptionResponse(Long id, Long coursId, Long etudiantId, LocalDateTime dateInscription) {
    public static InscriptionResponse from(Inscription i) {
        // getCours().getId() ne charge pas le cours : l'identifiant est déjà connu du proxy JPA
        return new InscriptionResponse(i.getId(), i.getCours().getId(), i.getEtudiantId(), i.getDateInscription());
    }
}
