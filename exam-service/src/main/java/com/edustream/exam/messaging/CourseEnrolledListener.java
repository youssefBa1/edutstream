package com.edustream.exam.messaging;

import com.edustream.exam.config.RabbitConfig;
import com.edustream.exam.service.InscriptionLocaleService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.AmqpRejectAndDontRequeueException;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.retry.support.RetrySynchronizationManager;
import org.springframework.stereotype.Component;

/**
 * Consomme CourseEnrolled : ajoute l'inscription à la réplique locale d'exam-service.
 *
 * Acquittement après traitement : si la méthode lève une exception, le message n'est pas perdu.
 * Il est retenté 3 fois (application.properties), puis rejeté vers exam.course-enrolled.dlq.
 */
@Component
public class CourseEnrolledListener {

    private static final Logger log = LoggerFactory.getLogger(CourseEnrolledListener.class);

    private final InscriptionLocaleService service;

    public CourseEnrolledListener(InscriptionLocaleService service) {
        this.service = service;
    }

    @RabbitListener(queues = RabbitConfig.Q_COURSE_ENROLLED)
    public void on(CourseEnrolled evenement) {
        if (evenement.eventId() == null || evenement.version() != 1 || evenement.payload() == null
                || evenement.payload().inscriptionId() == null || evenement.payload().coursId() == null
                || evenement.payload().etudiantId() == null) {
            throw new AmqpRejectAndDontRequeueException("CourseEnrolled invalide ou version inconnue : " + evenement);
        }
        try {
            service.enregistrer(evenement);
        } catch (RuntimeException e) {
            log.warn("CourseEnrolled {} : tentative {}/3 échouée : {}", evenement.eventId(), tentative(), e.getMessage());
            throw e;
        }
    }

    /** Numéro de la tentative en cours (1, 2 ou 3), pour suivre le retry dans les journaux. */
    private static int tentative() {
        return RetrySynchronizationManager.getContext() == null ? 1
                : RetrySynchronizationManager.getContext().getRetryCount() + 1;
    }
}
