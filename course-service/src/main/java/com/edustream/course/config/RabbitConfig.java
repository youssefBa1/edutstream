package com.edustream.course.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Côté producteur, course-service ne déclare que l'exchange sur lequel il publie.
 * La queue exam.course-enrolled et sa dead-letter queue sont déclarées par leur
 * consommateur (exam-service) : chaque service ne connaît que ce qu'il possède.
 */
@Configuration
public class RabbitConfig {

    public static final String EXCHANGE = "edu.events";
    public static final String RK_COURSE_ENROLLED = "course.enrolled";

    /** Exchange topic durable, partagé par tous les services EduStream. */
    @Bean
    public TopicExchange exchange() {
        return new TopicExchange(EXCHANGE, true, false);
    }

    /**
     * Messages en JSON. On réutilise l'ObjectMapper de Spring Boot pour que les dates
     * soient écrites en ISO-8601 ("2026-12-24T16:45:00Z") et non en nombre.
     * Spring Boot branche ce convertisseur sur le RabbitTemplate automatiquement.
     */
    @Bean
    public MessageConverter messageConverter(ObjectMapper objectMapper) {
        return new Jackson2JsonMessageConverter(objectMapper);
    }
}
