package com.edustream.grading.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import org.hibernate.annotations.Immutable;

/**
 * Une version d'une note (EF5). Insertion seule : @Immutable empêche Hibernate de la modifier,
 * et le compte MySQL notes_user n'a que SELECT et INSERT sur cette table.
 */
@Entity
@Immutable
@Table(name = "historique_note")
public class HistoriqueNote {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "note_id", nullable = false)
    private Note note;

    @Column(nullable = false)
    private int revision;

    @Column(name = "ancienne_valeur", precision = 5, scale = 2)
    private BigDecimal ancienneValeur;      // null pour la correction automatique

    @Column(name = "nouvelle_valeur", nullable = false, precision = 5, scale = 2)
    private BigDecimal nouvelleValeur;

    @Column(nullable = false)
    private String motif;

    @Column(nullable = false, length = 50)
    private String auteur;

    @Column(name = "date_modification", nullable = false)
    private LocalDateTime dateModification;

    protected HistoriqueNote() { }          // exigé par JPA

    public HistoriqueNote(Note note, BigDecimal ancienneValeur, String motif, String auteur) {
        this.note = note;
        this.revision = note.getRevision();
        this.ancienneValeur = ancienneValeur;
        this.nouvelleValeur = note.getValeur();
        this.motif = motif;
        this.auteur = auteur;
        this.dateModification = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public Note getNote() { return note; }
    public int getRevision() { return revision; }
    public BigDecimal getAncienneValeur() { return ancienneValeur; }
    public BigDecimal getNouvelleValeur() { return nouvelleValeur; }
    public String getMotif() { return motif; }
    public String getAuteur() { return auteur; }
    public LocalDateTime getDateModification() { return dateModification; }
}
