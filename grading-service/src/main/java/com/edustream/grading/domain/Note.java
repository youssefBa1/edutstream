package com.edustream.grading.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "note")
public class Note {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "copie_id", nullable = false, unique = true)
    private Long copieId;                   // copie d'exam-service : pas de clé étrangère

    @Column(name = "examen_id", nullable = false)
    private Long examenId;

    @Column(name = "etudiant_id", nullable = false)
    private Long etudiantId;

    @Column(nullable = false, precision = 5, scale = 2)
    private BigDecimal valeur;              // sur 20 : la valeur courante ; chaque version est dans historique_note

    @Enumerated(EnumType.STRING)            // texte, jamais l'ordinal
    @Column(length = 20, nullable = false)
    private StatutNote statut;

    @Column(nullable = false)
    private int revision;

    @Column(name = "date_correction", nullable = false)
    private LocalDateTime dateCorrection;

    @Column(name = "date_publication")
    private LocalDateTime datePublication;

    protected Note() { }                    // exigé par JPA

    /** Note créée par la correction automatique : statut CORRIGEE, révision 1. */
    public Note(Long copieId, Long examenId, Long etudiantId, BigDecimal valeur) {
        this.copieId = copieId;
        this.examenId = examenId;
        this.etudiantId = etudiantId;
        this.valeur = valeur;
        this.statut = StatutNote.CORRIGEE;
        this.revision = 1;
        this.dateCorrection = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public Long getCopieId() { return copieId; }
    public Long getExamenId() { return examenId; }
    public Long getEtudiantId() { return etudiantId; }
    public BigDecimal getValeur() { return valeur; }
    public StatutNote getStatut() { return statut; }
    public int getRevision() { return revision; }
    public LocalDateTime getDateCorrection() { return dateCorrection; }
    public LocalDateTime getDatePublication() { return datePublication; }

    public void setStatut(StatutNote statut) { this.statut = statut; }
    public void setDatePublication(LocalDateTime datePublication) { this.datePublication = datePublication; }

    /** Nouvelle valeur après ajustement : la révision augmente (les consommateurs ignorent les anciennes). */
    public void ajuster(BigDecimal valeur) {
        this.valeur = valeur;
        this.revision++;
    }
}
