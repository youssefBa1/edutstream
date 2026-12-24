package com.edustream.exam.messaging;

import com.edustream.exam.config.RabbitConfig;
import com.edustream.exam.service.CorrectionCopieService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.AmqpRejectAndDontRequeueException;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.retry.support.RetrySynchronizationManager;
import org.springframework.stereotype.Component;

/**
 * Consomme ExamGraded : la copie passe à CORRIGEE.
 * Acquittement après traitement ; en cas d'exception : 3 tentatives, puis exam.exam-graded.dlq.
 */
@Component
public class ExamGradedListener {

    private static final Logger log = LoggerFactory.getLogger(ExamGradedListener.class);

    private final CorrectionCopieService service;

    public ExamGradedListener(CorrectionCopieService service) {
        this.service = service;
    }

    @RabbitListener(queues = RabbitConfig.Q_EXAM_GRADED)
    public void on(ExamGraded evenement) {
        if (evenement.eventId() == null || evenement.version() != 1 || evenement.payload() == null
                || evenement.payload().copieId() == null || evenement.payload().noteId() == null) {
            throw new AmqpRejectAndDontRequeueException("ExamGraded invalide ou version inconnue : " + evenement);
        }
        try {
            service.marquerCorrigee(evenement);
        } catch (RuntimeException e) {
            log.warn("ExamGraded {} : tentative {}/3 échouée : {}", evenement.eventId(), tentative(), e.getMessage());
            throw e;
        }
    }

    /** Numéro de la tentative en cours (1, 2 ou 3), pour suivre le retry dans les journaux. */
    private static int tentative() {
        return RetrySynchronizationManager.getContext() == null ? 1
                : RetrySynchronizationManager.getContext().getRetryCount() + 1;
    }
}
