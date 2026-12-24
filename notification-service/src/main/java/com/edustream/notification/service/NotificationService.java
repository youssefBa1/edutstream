package com.edustream.notification.service;

import com.edustream.notification.domain.EvenementTraite;
import com.edustream.notification.domain.Notification;
import com.edustream.notification.messaging.GradePublished;
import com.edustream.notification.repository.EvenementTraiteRepository;
import com.edustream.notification.repository.NotificationRepository;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class NotificationService {

    private static final Logger log = LoggerFactory.getLogger(NotificationService.class);

    private final NotificationRepository notificationRepository;
    private final EvenementTraiteRepository evenementRepository;

    public NotificationService(NotificationRepository notificationRepository,
                               EvenementTraiteRepository evenementRepository) {
        this.notificationRepository = notificationRepository;
        this.evenementRepository = evenementRepository;
    }

    /** Les notifications d'un étudiant, la plus récente d'abord. */
    @Transactional(readOnly = true)
    public List<Notification> lister(Long etudiantId) {
        return notificationRepository.findByEtudiantIdOrderByDateCreationDescIdDesc(etudiantId);
    }

    /**
     * Crée la notification annonçant une note publiée (révision 1) ou modifiée (révision suivante).
     *
     * Traitement IDEMPOTENT et tolérant au désordre (dossier, section 3) :
     *  - eventId déjà traité                       -> doublon, ignoré
     *  - révision <= dernière révision déjà connue -> version ancienne arrivée en retard, ignorée :
     *    l'étudiant n'est jamais informé d'une valeur dépassée
     * La contrainte unique (note_id, revision) protège aussi contre deux livraisons simultanées.
     */
    @Transactional
    public void notifier(GradePublished evenement) {
        String eventId = evenement.eventId().toString();
        if (evenementRepository.existsById(eventId)) {
            log.info("GradePublished {} déjà traité : doublon ignoré", eventId);
            return;
        }
        GradePublished.Payload note = evenement.payload();
        int connue = notificationRepository.derniereRevision(note.noteId()).orElse(0);
        if (note.revision() <= connue) {
            log.info("Note {} : révision {} ignorée, la révision {} est déjà annoncée", note.noteId(),
                    note.revision(), connue);
        } else {
            String message = (note.revision() == 1 ? "Votre note de l'examen " + note.examenId() + " est publiée : "
                    : "Votre note de l'examen " + note.examenId() + " a été modifiée : ")
                    + note.valeur().stripTrailingZeros().toPlainString() + "/20";
            notificationRepository.save(new Notification(note.etudiantId(), note.noteId(), note.examenId(),
                    note.revision(), note.valeur(), message));
            log.info("Notification pour l'étudiant {} : {}", note.etudiantId(), message);
        }
        evenementRepository.save(new EvenementTraite(eventId, "GradePublished"));
    }
}
