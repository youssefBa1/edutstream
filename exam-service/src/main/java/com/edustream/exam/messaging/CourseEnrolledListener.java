package com.edustream.exam.messaging;

import com.edustream.exam.config.RabbitConfig;
import com.edustream.exam.service.InscriptionLocaleService;
import org.springframework.amqp.AmqpRejectAndDontRequeueException;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

/**
 * Consomme CourseEnrolled : ajoute l'inscription à la réplique locale d'exam-service.
 *
 * Acquittement après traitement : si la méthode lève une exception, le message n'est pas perdu.
 * Il est retenté 3 fois (application.properties), puis rejeté vers exam.course-enrolled.dlq.
 */
@Component
public class CourseEnrolledListener {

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
        service.enregistrer(evenement);
    }
}
