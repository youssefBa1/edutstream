package com.edustream.exam.service;

import com.edustream.exam.domain.Copie;
import com.edustream.exam.domain.EvenementTraite;
import com.edustream.exam.domain.StatutCopie;
import com.edustream.exam.exception.CopieIntrouvableException;
import com.edustream.exam.messaging.ExamGraded;
import com.edustream.exam.repository.CopieRepository;
import com.edustream.exam.repository.EvenementTraiteRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Applique l'événement ExamGraded : SOUMISE -> CORRIGEE. */
@Service
public class CorrectionCopieService {

    private static final Logger log = LoggerFactory.getLogger(CorrectionCopieService.class);

    private final CopieRepository copieRepository;
    private final EvenementTraiteRepository evenementRepository;

    public CorrectionCopieService(CopieRepository copieRepository, EvenementTraiteRepository evenementRepository) {
        this.copieRepository = copieRepository;
        this.evenementRepository = evenementRepository;
    }

    /**
     * Traitement IDEMPOTENT :
     *  - eventId déjà traité      -> doublon, ignoré
     *  - copie déjà CORRIGEE      -> rien à changer
     *  - copie inconnue           -> CopieIntrouvableException : 3 tentatives puis DLQ
     *  - copie encore EN_COURS    -> IllegalStateException : 3 tentatives puis DLQ (ne doit pas arriver,
     *                                une copie n'est corrigée qu'après sa remise)
     */
    @Transactional
    public void marquerCorrigee(ExamGraded evenement) {
        String eventId = evenement.eventId().toString();
        if (evenementRepository.existsById(eventId)) {
            log.info("ExamGraded {} déjà traité : doublon ignoré", eventId);
            return;
        }
        Long copieId = evenement.payload().copieId();
        Copie copie = copieRepository.findByIdPourModification(copieId)
                .orElseThrow(() -> new CopieIntrouvableException(copieId));
        if (copie.getStatut() == StatutCopie.CORRIGEE) {
            log.info("Copie {} déjà CORRIGEE : rien à changer", copieId);
        } else if (copie.getStatut().peutPasserA(StatutCopie.CORRIGEE)) {
            copie.setStatut(StatutCopie.CORRIGEE);
            copie.setNoteId(evenement.payload().noteId());
            log.info("Copie {} CORRIGEE (note {})", copieId, evenement.payload().noteId());
        } else {
            throw new IllegalStateException("La copie " + copieId + " est " + copie.getStatut()
                    + " : elle ne peut pas passer à CORRIGEE");
        }
        evenementRepository.save(new EvenementTraite(eventId, "ExamGraded"));
    }
}
