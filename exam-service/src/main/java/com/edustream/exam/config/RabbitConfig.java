package com.edustream.exam.config;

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
 * Topologie RabbitMQ d'exam-service (dossier, figure 3).
 *
 *   edu.events --course.enrolled--> exam.course-enrolled  (consommée ici)
 *                                        | échec après 3 tentatives
 *   edu.dlx    --exam.course-enrolled--> exam.course-enrolled.dlq
 *
 *   edu.events --exam.graded-->     exam.exam-graded      (consommée ici, DLQ exam.exam-graded.dlq)
 *
 * exam-service PUBLIE aussi ExamSubmitted (routing key exam.submitted) : la queue
 * grading.exam-submitted appartient à son consommateur, grading-service.
 * Chaque service déclare les queues qu'il consomme ; les déclarations sont idempotentes.
 */
@Configuration
public class RabbitConfig {

    public static final String EXCHANGE = "edu.events";
    public static final String DLX = "edu.dlx";

    public static final String RK_COURSE_ENROLLED = "course.enrolled";
    public static final String Q_COURSE_ENROLLED = "exam.course-enrolled";

    public static final String RK_EXAM_SUBMITTED = "exam.submitted";

    public static final String RK_EXAM_GRADED = "exam.graded";
    public static final String Q_EXAM_GRADED = "exam.exam-graded";

    /** Exchange topic durable, partagé par tous les services EduStream. */
    @Bean
    public TopicExchange exchange() {
        return new TopicExchange(EXCHANGE, true, false);
    }

    /** Dead-letter exchange : reçoit les messages rejetés après 3 tentatives. */
    @Bean
    public DirectExchange deadLetterExchange() {
        return new DirectExchange(DLX, true, false);
    }

    /** Queue durable : les inscriptions attendent ici si exam-service est arrêté. */
    @Bean
    public Queue courseEnrolledQueue() {
        return QueueBuilder.durable(Q_COURSE_ENROLLED)
                .withArgument("x-dead-letter-exchange", DLX)
                .withArgument("x-dead-letter-routing-key", Q_COURSE_ENROLLED)
                .build();
    }

    @Bean
    public Queue courseEnrolledDlq() {
        return QueueBuilder.durable(Q_COURSE_ENROLLED + ".dlq").build();
    }

    @Bean
    public Binding courseEnrolledBinding() {
        return BindingBuilder.bind(courseEnrolledQueue()).to(exchange()).with(RK_COURSE_ENROLLED);
    }

    @Bean
    public Binding courseEnrolledDlqBinding() {
        return BindingBuilder.bind(courseEnrolledDlq()).to(deadLetterExchange()).with(Q_COURSE_ENROLLED);
    }

    /** Queue durable : les corrections attendent ici si exam-service est arrêté. */
    @Bean
    public Queue examGradedQueue() {
        return QueueBuilder.durable(Q_EXAM_GRADED)
                .withArgument("x-dead-letter-exchange", DLX)
                .withArgument("x-dead-letter-routing-key", Q_EXAM_GRADED)
                .build();
    }

    @Bean
    public Queue examGradedDlq() {
        return QueueBuilder.durable(Q_EXAM_GRADED + ".dlq").build();
    }

    @Bean
    public Binding examGradedBinding() {
        return BindingBuilder.bind(examGradedQueue()).to(exchange()).with(RK_EXAM_GRADED);
    }

    @Bean
    public Binding examGradedDlqBinding() {
        return BindingBuilder.bind(examGradedDlq()).to(deadLetterExchange()).with(Q_EXAM_GRADED);
    }

    /** Messages en JSON, dates ISO-8601 (ObjectMapper de Spring Boot). */
    @Bean
    public MessageConverter messageConverter(ObjectMapper objectMapper) {
        return new Jackson2JsonMessageConverter(objectMapper);
    }
}
