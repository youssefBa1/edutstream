package com.edustream.exam.messaging;

import java.time.Instant;
import java.util.UUID;

/**
 * Événement CourseEnrolled v1, reçu de course-service (routing key course.enrolled).
 * Copie locale du format : aucune classe n'est partagée entre les services.
 * Les champs inconnus sont ignorés : course-service peut en ajouter sans casser exam-service.
 */
public record CourseEnrolled(UUID eventId, String type, int version, Instant occurredAt, Payload payload) {

    public record Payload(Long inscriptionId, Long coursId, Long etudiantId) { }
}
