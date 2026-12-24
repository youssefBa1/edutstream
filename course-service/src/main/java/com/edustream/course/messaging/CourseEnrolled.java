package com.edustream.course.messaging;

import com.edustream.course.domain.Inscription;
import java.time.Instant;
import java.util.UUID;

/**
 * Événement CourseEnrolled v1 : un étudiant vient d'être inscrit à un cours.
 * Routing key course.enrolled, consommé par exam-service (réplique des inscriptions).
 *
 * Nom au passé, immuable (record), versionné, horodaté, eventId unique pour
 * détecter les doublons. Le payload ne porte que l'essentiel, pas l'entité.
 * exam-service a sa propre copie de ce format : aucune classe n'est partagée.
 */
public record CourseEnrolled(UUID eventId, String type, int version, Instant occurredAt, Payload payload) {

    public record Payload(Long inscriptionId, Long coursId, Long etudiantId) { }

    public static CourseEnrolled de(Inscription i) {
        return new CourseEnrolled(UUID.randomUUID(), "CourseEnrolled", 1, Instant.now(),
                new Payload(i.getId(), i.getCours().getId(), i.getEtudiantId()));
    }
}
