package com.edustream.exam.messaging;

import com.edustream.exam.domain.Copie;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.ZoneId;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

/**
 * Événement ExamSubmitted v1 : une copie a été remise. Routing key exam.submitted,
 * consommé par grading-service, qui corrige la copie.
 *
 * Il transporte les réponses : grading-service n'a pas besoin de rappeler exam-service.
 *
 * L'eventId est DÉTERMINÉ par la copie : une copie n'est remise qu'une fois, c'est un seul fait.
 * Si la tâche planifiée republie l'événement, le message porte le même eventId et
 * grading-service le reconnaît comme un doublon.
 */
public record ExamSubmitted(UUID eventId, String type, int version, Instant occurredAt, Payload payload) {

    public record Payload(Long copieId, Long examenId, Long etudiantId, Instant remiseLe,
                          List<ReponseSoumise> reponses) { }

    public record ReponseSoumise(Long questionId, String valeur) { }

    public static ExamSubmitted de(Copie c) {
        Instant remiseLe = c.getDateRemise().atZone(ZoneId.systemDefault()).toInstant();
        UUID eventId = UUID.nameUUIDFromBytes(("ExamSubmitted:copie:" + c.getId()).getBytes(StandardCharsets.UTF_8));
        List<ReponseSoumise> reponses = c.getReponses().stream()
                .map(r -> new ReponseSoumise(r.getQuestion().getId(), r.getValeur()))
                .sorted(Comparator.comparing(ReponseSoumise::questionId))
                .toList();
        return new ExamSubmitted(eventId, "ExamSubmitted", 1, remiseLe,
                new Payload(c.getId(), c.getExamen().getId(), c.getEtudiantId(), remiseLe, reponses));
    }
}
