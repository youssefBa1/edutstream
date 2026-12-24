package com.edustream.grading.messaging;

import com.edustream.grading.config.RabbitConfig;
import com.edustream.grading.exception.PublicationEvenementException;
import java.util.concurrent.TimeUnit;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.rabbit.connection.CorrelationData;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

/**
 * Publie les événements de grading-service sur l'exchange edu.events.
 * La publication est CONFIRMÉE : accusé de RabbitMQ (publisher confirm) et message routé vers
 * au moins une queue (mandatory). Sinon : PublicationEvenementException, qui annule la
 * transaction en cours (la note n'est pas enregistrée sans son événement).
 */
@Component
public class EvenementPublisher {

    private static final Logger log = LoggerFactory.getLogger(EvenementPublisher.class);
    private static final long DELAI_CONFIRMATION_SECONDES = 5;

    private final RabbitTemplate rabbitTemplate;

    public EvenementPublisher(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void publier(ExamGraded evenement) {
        envoyer(RabbitConfig.RK_EXAM_GRADED, evenement.eventId().toString(), evenement);
    }

    public void publier(GradePublished evenement) {
        envoyer(RabbitConfig.RK_GRADE_PUBLISHED, evenement.eventId().toString(), evenement);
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
            log.info("Événement publié : {} {}", routingKey, eventId);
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
