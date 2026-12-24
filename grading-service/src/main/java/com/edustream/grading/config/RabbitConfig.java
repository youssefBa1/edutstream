package com.edustream.grading.config;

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
 * Topologie RabbitMQ de grading-service (dossier, figure 3).
 *
 *   edu.events --exam.submitted--> grading.exam-submitted  (consommée ici)
 *                                        | échec après 3 tentatives (ex. examen sans corrigé)
 *   edu.dlx    --grading.exam-submitted--> grading.exam-submitted.dlq
 *
 * grading-service PUBLIE ExamGraded (exam.graded, pour exam-service) et
 * GradePublished (grade.published, pour notification-service).
 */
@Configuration
public class RabbitConfig {

    public static final String EXCHANGE = "edu.events";
    public static final String DLX = "edu.dlx";

    public static final String RK_EXAM_SUBMITTED = "exam.submitted";
    public static final String Q_EXAM_SUBMITTED = "grading.exam-submitted";

    public static final String RK_EXAM_GRADED = "exam.graded";
    public static final String RK_GRADE_PUBLISHED = "grade.published";

    @Bean
    public TopicExchange exchange() {
        return new TopicExchange(EXCHANGE, true, false);
    }

    @Bean
    public DirectExchange deadLetterExchange() {
        return new DirectExchange(DLX, true, false);
    }

    /** Queue durable : si grading-service est arrêté pendant l'examen, les copies attendent ici. */
    @Bean
    public Queue examSubmittedQueue() {
        return QueueBuilder.durable(Q_EXAM_SUBMITTED)
                .withArgument("x-dead-letter-exchange", DLX)
                .withArgument("x-dead-letter-routing-key", Q_EXAM_SUBMITTED)
                .build();
    }

    @Bean
    public Queue examSubmittedDlq() {
        return QueueBuilder.durable(Q_EXAM_SUBMITTED + ".dlq").build();
    }

    @Bean
    public Binding examSubmittedBinding() {
        return BindingBuilder.bind(examSubmittedQueue()).to(exchange()).with(RK_EXAM_SUBMITTED);
    }

    @Bean
    public Binding examSubmittedDlqBinding() {
        return BindingBuilder.bind(examSubmittedDlq()).to(deadLetterExchange()).with(Q_EXAM_SUBMITTED);
    }

    /** Messages en JSON, dates ISO-8601 (ObjectMapper de Spring Boot). */
    @Bean
    public MessageConverter messageConverter(ObjectMapper objectMapper) {
        return new Jackson2JsonMessageConverter(objectMapper);
    }
}
