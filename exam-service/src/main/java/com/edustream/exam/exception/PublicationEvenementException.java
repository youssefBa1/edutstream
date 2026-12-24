package com.edustream.exam.exception;

/** L'événement n'a pas pu être remis à RabbitMQ (il sera republié par la tâche planifiée). */
public class PublicationEvenementException extends RuntimeException {
    public PublicationEvenementException(String message) {
        super(message);
    }
}
