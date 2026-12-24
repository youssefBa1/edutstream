package com.edustream.exam.dto;

import com.edustream.exam.domain.Copie;
import com.edustream.exam.domain.StatutCopie;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

/** La copie. noteId est connu une fois la copie CORRIGEE ; la valeur de la note n'est pas ici (grading-service). */
public record CopieResponse(Long id, Long examenId, Long etudiantId, StatutCopie statut,
                            LocalDateTime dateDebut, LocalDateTime dateRemise, Long noteId,
                            List<ReponseResponse> reponses) {
    public static CopieResponse from(Copie c) {
        return new CopieResponse(c.getId(), c.getExamen().getId(), c.getEtudiantId(), c.getStatut(),
                c.getDateDebut(), c.getDateRemise(), c.getNoteId(),
                c.getReponses().stream().map(ReponseResponse::from)
                        .sorted(Comparator.comparing(ReponseResponse::questionId)).toList());
    }
}
