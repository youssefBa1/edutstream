package com.edustream.grading.messaging;

import com.edustream.grading.config.RabbitConfig;
import com.edustream.grading.service.CorrectionService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.AmqpRejectAndDontRequeueException;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.retry.support.RetrySynchronizationManager;
import org.springframework.stereotype.Component;

/**
 * Consomme ExamSubmitted : corrige la copie.
 * Acquittement après traitement ; en cas d'exception : 3 tentatives, puis grading.exam-submitted.dlq.
 */
@Component
public class ExamSubmittedListener {

    private static final Logger log = LoggerFactory.getLogger(ExamSubmittedListener.class);

    private final CorrectionService service;

    public ExamSubmittedListener(CorrectionService service) {
        this.service = service;
    }

    @RabbitListener(queues = RabbitConfig.Q_EXAM_SUBMITTED)
    public void on(ExamSubmitted evenement) {
        if (evenement.eventId() == null || evenement.version() != 1 || evenement.payload() == null
                || evenement.payload().copieId() == null || evenement.payload().examenId() == null
                || evenement.payload().etudiantId() == null) {
            throw new AmqpRejectAndDontRequeueException("ExamSubmitted invalide ou version inconnue : " + evenement);
        }
        try {
            service.corriger(evenement);
        } catch (RuntimeException e) {
            log.warn("ExamSubmitted {} : tentative {}/3 échouée : {}", evenement.eventId(), tentative(), e.getMessage());
            throw e;
        }
    }

    /** Numéro de la tentative en cours (1, 2 ou 3), pour suivre le retry dans les journaux. */
    private static int tentative() {
        return RetrySynchronizationManager.getContext() == null ? 1
                : RetrySynchronizationManager.getContext().getRetryCount() + 1;
    }
}
