package com.edustream.course.exception;

/** L'événement n'a pas pu être remis à RabbitMQ : l'opération est annulée (503). */
public class PublicationEvenementException extends RuntimeException {
    public PublicationEvenementException(String message) {
        super(message);
    }
}
