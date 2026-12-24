package com.edustream.notification.dto;

import com.edustream.notification.domain.Notification;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record NotificationResponse(Long id, Long etudiantId, Long noteId, Long examenId, int revision,
                                   BigDecimal valeur, String message, LocalDateTime dateCreation) {
    public static NotificationResponse from(Notification n) {
        return new NotificationResponse(n.getId(), n.getEtudiantId(), n.getNoteId(), n.getExamenId(),
                n.getRevision(), n.getValeur(), n.getMessage(), n.getDateCreation());
    }
}
