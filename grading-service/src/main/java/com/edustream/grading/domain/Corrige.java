package com.edustream.grading.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/** La bonne réponse et le barème d'UNE question d'un examen. */
@Entity
@Table(name = "corrige")
public class Corrige {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "examen_id", nullable = false)
    private Long examenId;                  // examen d'exam-service : simple identifiant, pas de clé étrangère

    @Column(name = "question_id", nullable = false)
    private Long questionId;

    @Column(name = "bonne_reponse", nullable = false, length = 50)
    private String bonneReponse;            // normalisée : "A,C"

    @Column(nullable = false, precision = 5, scale = 2)
    private BigDecimal points;

    @Column(name = "enseignant_id", nullable = false)
    private Long enseignantId;

    @Column(name = "date_depot")
    private LocalDateTime dateDepot;

    protected Corrige() { }                 // exigé par JPA

    public Corrige(Long examenId, Long questionId, String bonneReponse, BigDecimal points, Long enseignantId) {
        this.examenId = examenId;
        this.questionId = questionId;
        this.bonneReponse = bonneReponse;
        this.points = points;
        this.enseignantId = enseignantId;
        this.dateDepot = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public Long getExamenId() { return examenId; }
    public Long getQuestionId() { return questionId; }
    public String getBonneReponse() { return bonneReponse; }
    public BigDecimal getPoints() { return points; }
    public Long getEnseignantId() { return enseignantId; }
    public LocalDateTime getDateDepot() { return dateDepot; }
}
