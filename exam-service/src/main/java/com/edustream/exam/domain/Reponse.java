package com.edustream.exam.domain;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/** La réponse d'une copie à une question. Une seule par question : un nouveau PUT la remplace. */
@Entity
@Table(name = "reponse")
public class Reponse {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "copie_id", nullable = false)
    private Copie copie;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "question_id", nullable = false)
    private Question question;

    @Column(nullable = false, length = 50)
    private String valeur;                  // ex. "B" ou "A,C"

    @Column(name = "date_maj", nullable = false)
    private LocalDateTime dateMaj;

    protected Reponse() { }                 // exigé par JPA

    public Reponse(Copie copie, Question question, String valeur) {
        this.copie = copie;
        this.question = question;
        this.valeur = valeur;
        this.dateMaj = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public Copie getCopie() { return copie; }
    public Question getQuestion() { return question; }
    public String getValeur() { return valeur; }
    public LocalDateTime getDateMaj() { return dateMaj; }

    /** Remplace la valeur et met à jour la date de dernière modification. */
    public void setValeur(String valeur) {
        this.valeur = valeur;
        this.dateMaj = LocalDateTime.now();
    }
}
