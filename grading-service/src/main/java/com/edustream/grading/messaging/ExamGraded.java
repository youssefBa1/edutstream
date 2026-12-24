package com.edustream.grading.messaging;

import com.edustream.grading.domain.Note;
import java.time.Instant;
import java.util.UUID;

/**
 * Événement ExamGraded v1 : la copie est corrigée. Routing key exam.graded, consommé par
 * exam-service, qui passe la copie à CORRIGEE.
 * Il ne porte PAS la valeur de la note : elle reste confidentielle jusqu'à la publication.
 */
public record ExamGraded(UUID eventId, String type, int version, Instant occurredAt, Payload payload) {

    public record Payload(Long copieId, Long noteId) { }

    public static ExamGraded de(Note n) {
        return new ExamGraded(UUID.randomUUID(), "ExamGraded", 1, Instant.now(),
                new Payload(n.getCopieId(), n.getId()));
    }
}
