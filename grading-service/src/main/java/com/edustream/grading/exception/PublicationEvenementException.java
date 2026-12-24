package com.edustream.grading.exception;

/** L'événement n'a pas pu être remis à RabbitMQ (l'opération est annulée). */
public class PublicationEvenementException extends RuntimeException {
    public PublicationEvenementException(String message) {
        super(message);
    }
}
