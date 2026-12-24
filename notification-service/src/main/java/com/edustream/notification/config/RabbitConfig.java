package com.edustream.notification.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Topologie RabbitMQ de notification-service (dossier, figure 3). Il ne fait que consommer.
 *
 *   edu.events --grade.published--> notification.grade-published
 *                                        | échec après 3 tentatives
 *   edu.dlx    --notification.grade-published--> notification.grade-published.dlq
 */
@Configuration
public class RabbitConfig {

    public static final String EXCHANGE = "edu.events";
    public static final String DLX = "edu.dlx";

    public static final String RK_GRADE_PUBLISHED = "grade.published";
    public static final String Q_GRADE_PUBLISHED = "notification.grade-published";

    @Bean
    public TopicExchange exchange() {
        return new TopicExchange(EXCHANGE, true, false);
    }

    @Bean
    public DirectExchange deadLetterExchange() {
        return new DirectExchange(DLX, true, false);
    }

    /** Queue durable : si notification-service est arrêté, les notes publiées attendent ici. */
    @Bean
    public Queue gradePublishedQueue() {
        return QueueBuilder.durable(Q_GRADE_PUBLISHED)
                .withArgument("x-dead-letter-exchange", DLX)
                .withArgument("x-dead-letter-routing-key", Q_GRADE_PUBLISHED)
                .build();
    }

    @Bean
    public Queue gradePublishedDlq() {
        return QueueBuilder.durable(Q_GRADE_PUBLISHED + ".dlq").build();
    }

    @Bean
    public Binding gradePublishedBinding() {
        return BindingBuilder.bind(gradePublishedQueue()).to(exchange()).with(RK_GRADE_PUBLISHED);
    }

    @Bean
    public Binding gradePublishedDlqBinding() {
        return BindingBuilder.bind(gradePublishedDlq()).to(deadLetterExchange()).with(Q_GRADE_PUBLISHED);
    }

    /** Messages en JSON, dates ISO-8601 (ObjectMapper de Spring Boot). */
    @Bean
    public MessageConverter messageConverter(ObjectMapper objectMapper) {
        return new Jackson2JsonMessageConverter(objectMapper);
    }
}
