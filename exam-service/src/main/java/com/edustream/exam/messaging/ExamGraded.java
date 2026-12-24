package com.edustream.exam.messaging;

import java.time.Instant;
import java.util.UUID;

/**
 * Événement ExamGraded v1, reçu de grading-service (routing key exam.graded) : la copie est corrigée.
 * Copie locale du format. Il ne porte pas la valeur de la note, qui reste confidentielle.
 */
public record ExamGraded(UUID eventId, String type, int version, Instant occurredAt, Payload payload) {

    public record Payload(Long copieId, Long noteId) { }
}
