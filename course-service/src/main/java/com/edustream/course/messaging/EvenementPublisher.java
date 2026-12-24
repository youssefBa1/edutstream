package com.edustream.course.messaging;

import com.edustream.course.config.RabbitConfig;
import com.edustream.course.exception.PublicationEvenementException;
import java.util.concurrent.TimeUnit;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.rabbit.connection.CorrelationData;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

/**
 * Publie les événements de course-service sur l'exchange edu.events.
 *
 * La publication est CONFIRMÉE : on attend l'accusé de RabbitMQ (publisher confirm) et on
 * vérifie que le message a bien été routé vers au moins une queue (mandatory). Sinon on lève
 * PublicationEvenementException : appelée dans la transaction de l'inscription, elle annule
 * l'inscription (réponse 503) plutôt que de garder une inscription dont exam-service
 * n'entendrait jamais parler.
 */
@Component
public class EvenementPublisher {

    private static final Logger log = LoggerFactory.getLogger(EvenementPublisher.class);
    private static final long DELAI_CONFIRMATION_SECONDES = 5;

    private final RabbitTemplate rabbitTemplate;

    public EvenementPublisher(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void publier(CourseEnrolled evenement) {
        envoyer(RabbitConfig.RK_COURSE_ENROLLED, evenement.eventId().toString(), evenement);
    }

    private void envoyer(String routingKey, String eventId, Object evenement) {
        CorrelationData correlation = new CorrelationData(eventId);
        try {
            rabbitTemplate.convertAndSend(RabbitConfig.EXCHANGE, routingKey, evenement, message -> {
                message.getMessageProperties().setMessageId(eventId);   // visible dans la console RabbitMQ
                return message;
            }, correlation);

            CorrelationData.Confirm confirmation =
                    correlation.getFuture().get(DELAI_CONFIRMATION_SECONDES, TimeUnit.SECONDS);
            if (!confirmation.isAck()) {
                throw new PublicationEvenementException("RabbitMQ a refusé l'événement " + eventId
                        + " (" + confirmation.getReason() + ")");
            }
            if (correlation.getReturned() != null) {
                throw new PublicationEvenementException("Aucune queue n'est liée à la routing key "
                        + routingKey + " : l'événement " + eventId + " serait perdu");
            }
            log.info("Événement publié : {} {} {}", routingKey, eventId, evenement);
        } catch (PublicationEvenementException e) {
            throw e;
        } catch (AmqpException e) {
            throw new PublicationEvenementException("RabbitMQ est injoignable : " + e.getMessage());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new PublicationEvenementException("Publication interrompue");
        } catch (Exception e) {   // délai de confirmation dépassé
            throw new PublicationEvenementException("Pas de confirmation de RabbitMQ pour l'événement " + eventId);
        }
    }
}
