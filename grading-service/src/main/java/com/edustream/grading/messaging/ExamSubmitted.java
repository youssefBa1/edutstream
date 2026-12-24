package com.edustream.grading.messaging;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Événement ExamSubmitted v1, reçu d'exam-service (routing key exam.submitted).
 * Copie locale du format : aucune classe n'est partagée entre les services.
 */
public record ExamSubmitted(UUID eventId, String type, int version, Instant occurredAt, Payload payload) {

    public record Payload(Long copieId, Long examenId, Long etudiantId, Instant remiseLe,
                          List<ReponseSoumise> reponses) { }

    public record ReponseSoumise(Long questionId, String valeur) { }
}
