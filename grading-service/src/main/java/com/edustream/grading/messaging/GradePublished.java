package com.edustream.grading.messaging;

import com.edustream.grading.domain.Note;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/**
 * Événement GradePublished v1 : une note est visible par l'étudiant. Routing key grade.published,
 * consommé par notification-service. Publié à la publication, puis à chaque ajustement d'une
 * note déjà publiée : la révision permet au consommateur d'ignorer une version plus ancienne
 * arrivée en retard (l'ordre des messages n'est pas garanti).
 */
public record GradePublished(UUID eventId, String type, int version, Instant occurredAt, Payload payload) {

    public record Payload(Long noteId, Long examenId, Long etudiantId, BigDecimal valeur, int revision) { }

    public static GradePublished de(Note n) {
        return new GradePublished(UUID.randomUUID(), "GradePublished", 1, Instant.now(),
                new Payload(n.getId(), n.getExamenId(), n.getEtudiantId(), n.getValeur(), n.getRevision()));
    }
}
