package com.edustream.notification.messaging;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/**
 * Événement GradePublished v1, reçu de grading-service (routing key grade.published).
 * Copie locale du format : aucune classe n'est partagée entre les services.
 */
public record GradePublished(UUID eventId, String type, int version, Instant occurredAt, Payload payload) {

    public record Payload(Long noteId, Long examenId, Long etudiantId, BigDecimal valeur, int revision) { }
}
