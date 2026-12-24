package com.edustream.exam.service;

import com.edustream.exam.domain.EvenementTraite;
import com.edustream.exam.domain.InscriptionLocale;
import com.edustream.exam.messaging.CourseEnrolled;
import com.edustream.exam.repository.EvenementTraiteRepository;
import com.edustream.exam.repository.InscriptionLocaleRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Tient à jour la réplique locale des inscriptions (EF2), à partir des événements CourseEnrolled. */
@Service
public class InscriptionLocaleService {

    private static final Logger log = LoggerFactory.getLogger(InscriptionLocaleService.class);

    private final InscriptionLocaleRepository inscriptionRepository;
    private final EvenementTraiteRepository evenementRepository;

    public InscriptionLocaleService(InscriptionLocaleRepository inscriptionRepository,
                                    EvenementTraiteRepository evenementRepository) {
        this.inscriptionRepository = inscriptionRepository;
        this.evenementRepository = evenementRepository;
    }

    /**
     * Traitement IDEMPOTENT : l'effet n'est appliqué qu'une fois, même si le message arrive deux fois.
     *  - eventId déjà dans evenement_traite -> doublon, ignoré
     *  - inscription déjà présente          -> rien à ajouter (même inscription, autre eventId)
     * L'inscription et l'eventId sont enregistrés dans la MÊME transaction : tout ou rien.
     * Deux livraisons simultanées : la clé primaire de evenement_traite en refuse une, qui est
     * retentée et reconnue comme doublon.
     */
    @Transactional
    public void enregistrer(CourseEnrolled evenement) {
        String eventId = evenement.eventId().toString();
        if (evenementRepository.existsById(eventId)) {
            log.info("CourseEnrolled {} déjà traité : doublon ignoré", eventId);
            return;
        }
        CourseEnrolled.Payload p = evenement.payload();
        if (inscriptionRepository.existsByInscriptionId(p.inscriptionId())
                || inscriptionRepository.existsByCoursIdAndEtudiantId(p.coursId(), p.etudiantId())) {
            log.info("Inscription {} déjà connue : rien à ajouter", p.inscriptionId());
        } else {
            inscriptionRepository.save(new InscriptionLocale(p.inscriptionId(), p.coursId(), p.etudiantId()));
            log.info("Inscription ajoutée à la réplique : étudiant {} au cours {}", p.etudiantId(), p.coursId());
        }
        evenementRepository.save(new EvenementTraite(eventId, "CourseEnrolled"));
    }
}
