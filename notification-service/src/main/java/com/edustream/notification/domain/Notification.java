package com.edustream.notification.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Un message destiné à un étudiant. Prototype : le message est enregistré et consultable par l'API ;
 * en production, il serait aussi envoyé par courriel.
 */
@Entity
@Table(name = "notification")
public class Notification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "etudiant_id", nullable = false)
    private Long etudiantId;                // identifiant de l'annuaire : pas de clé étrangère

    @Column(name = "note_id", nullable = false)
    private Long noteId;                    // note de grading-service : pas de clé étrangère

    @Column(name = "examen_id", nullable = false)
    private Long examenId;

    @Column(nullable = false)
    private int revision;

    @Column(nullable = false, precision = 5, scale = 2)
    private BigDecimal valeur;

    @Column(nullable = false)
    private String message;

    @Column(name = "date_creation", nullable = false)
    private LocalDateTime dateCreation;

    protected Notification() { }           // exigé par JPA

    public Notification(Long etudiantId, Long noteId, Long examenId, int revision, BigDecimal valeur, String message) {
        this.etudiantId = etudiantId;
        this.noteId = noteId;
        this.examenId = examenId;
        this.revision = revision;
        this.valeur = valeur;
        this.message = message;
        this.dateCreation = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public Long getEtudiantId() { return etudiantId; }
    public Long getNoteId() { return noteId; }
    public Long getExamenId() { return examenId; }
    public int getRevision() { return revision; }
    public BigDecimal getValeur() { return valeur; }
    public String getMessage() { return message; }
    public LocalDateTime getDateCreation() { return dateCreation; }
}
