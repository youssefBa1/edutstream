package com.edustream.exam.service;

import com.edustream.exam.domain.StatutCopie;
import com.edustream.exam.repository.CopieRepository;
import java.time.LocalDateTime;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/** Les deux tâches de fond d'exam-service. Les délais sont réglés dans application.properties. */
@Component
public class TachesPlanifiees {

    private static final Logger log = LoggerFactory.getLogger(TachesPlanifiees.class);

    private final CopieRepository copieRepository;
    private final CopieService copieService;
    private final PublicationCopieService publicationService;

    public TachesPlanifiees(CopieRepository copieRepository, CopieService copieService,
                            PublicationCopieService publicationService) {
        this.copieRepository = copieRepository;
        this.copieService = copieService;
        this.publicationService = publicationService;
    }

    /**
     * Republication : toute copie SOUMISE dont ExamSubmitted n'est pas confirmé est republiée.
     * On laisse 5 s à la publication normale (juste après la remise) avant de la remplacer.
     */
    @Scheduled(fixedDelayString = "${edustream.republication.delai-ms}")
    public void republierCopiesNonPubliees() {
        List<Long> ids = copieRepository.findIdsNonPubliees(StatutCopie.SOUMISE, LocalDateTime.now().minusSeconds(5));
        if (!ids.isEmpty()) {
            log.info("Republication de ExamSubmitted pour {} copie(s) : {}", ids.size(), ids);
            ids.forEach(publicationService::publier);
        }
    }

    /**
     * Remise automatique (EF3) : à l'heure de fin + tolérance, les copies encore ouvertes sont remises.
     * Chaque remise publie ensuite ExamSubmitted, comme une remise faite par l'étudiant.
     */
    @Scheduled(fixedDelayString = "${edustream.remise-auto.delai-ms}")
    public void remettreCopiesExpirees() {
        LocalDateTime limite = LocalDateTime.now().minus(CopieService.TOLERANCE_RESEAU);
        List<Long> ids = copieRepository.findIdsOuvertesExamenTermine(StatutCopie.EN_COURS, limite);
        if (!ids.isEmpty()) {
            log.info("Remise automatique de {} copie(s) : {}", ids.size(), ids);
            ids.forEach(copieService::remettreAutomatiquement);
        }
    }
}
