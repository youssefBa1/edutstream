package com.edustream.notification.messaging;

import com.edustream.notification.config.RabbitConfig;
import com.edustream.notification.service.NotificationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.AmqpRejectAndDontRequeueException;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.retry.support.RetrySynchronizationManager;
import org.springframework.stereotype.Component;

/**
 * Consomme GradePublished : crée la notification de l'étudiant.
 * Acquittement après traitement ; en cas d'exception : 3 tentatives, puis notification.grade-published.dlq.
 */
@Component
public class GradePublishedListener {

    private static final Logger log = LoggerFactory.getLogger(GradePublishedListener.class);

    private final NotificationService service;

    public GradePublishedListener(NotificationService service) {
        this.service = service;
    }

    @RabbitListener(queues = RabbitConfig.Q_GRADE_PUBLISHED)
    public void on(GradePublished evenement) {
        if (evenement.eventId() == null || evenement.version() != 1 || evenement.payload() == null
                || evenement.payload().noteId() == null || evenement.payload().examenId() == null
                || evenement.payload().etudiantId() == null || evenement.payload().valeur() == null
                || evenement.payload().revision() < 1) {
            throw new AmqpRejectAndDontRequeueException("GradePublished invalide ou version inconnue : " + evenement);
        }
        try {
            service.notifier(evenement);
        } catch (RuntimeException e) {
            log.warn("GradePublished {} : tentative {}/3 échouée : {}", evenement.eventId(), tentative(), e.getMessage());
            throw e;
        }
    }

    /** Numéro de la tentative en cours (1, 2 ou 3), pour suivre le retry dans les journaux. */
    private static int tentative() {
        return RetrySynchronizationManager.getContext() == null ? 1
                : RetrySynchronizationManager.getContext().getRetryCount() + 1;
    }
}
