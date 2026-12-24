package com.edustream.exam.domain;

import jakarta.persistence.*;
import java.util.Arrays;
import java.util.List;

/** Une question à choix. La bonne réponse n'est PAS ici : elle est dans le corrigé de grading-service. */
@Entity
@Table(name = "question")
public class Question {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "examen_id", nullable = false)
    private Examen examen;

    @Column(nullable = false)
    private int numero;

    @Column(nullable = false, length = 500)
    private String enonce;

    @Column(nullable = false, length = 50)
    private String choix;                   // ex. "A,B,C,D"

    protected Question() { }                // exigé par JPA

    Question(Examen examen, int numero, String enonce, String choix) {
        this.examen = examen;
        this.numero = numero;
        this.enonce = enonce;
        this.choix = choix;
    }

    /** Les choix proposés, ex. [A, B, C, D]. */
    public List<String> listeChoix() {
        return Arrays.asList(choix.split(","));
    }

    public Long getId() { return id; }
    public Examen getExamen() { return examen; }
    public int getNumero() { return numero; }
    public String getEnonce() { return enonce; }
    public String getChoix() { return choix; }
}
