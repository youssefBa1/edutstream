package com.edustream.exam.domain;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "copie")
public class Copie {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "examen_id", nullable = false)
    private Examen examen;

    @Column(name = "etudiant_id", nullable = false)
    private Long etudiantId;                // identifiant de l'annuaire : pas de clé étrangère

    @Enumerated(EnumType.STRING)            // texte, jamais l'ordinal
    @Column(length = 20, nullable = false)
    private StatutCopie statut;

    @Column(name = "date_debut", nullable = false)
    private LocalDateTime dateDebut;

    @Column(name = "date_remise")
    private LocalDateTime dateRemise;

    @Column(name = "evenement_publie", nullable = false)
    private boolean evenementPublie;        // ExamSubmitted confirmé par RabbitMQ

    @Column(name = "note_id")
    private Long noteId;                    // note de grading-service, reçue par ExamGraded (sans sa valeur)

    @OneToMany(mappedBy = "copie")
    private List<Reponse> reponses = new ArrayList<>();

    protected Copie() { }                   // exigé par JPA

    public Copie(Examen examen, Long etudiantId) {
        this.examen = examen;
        this.etudiantId = etudiantId;
        this.statut = StatutCopie.EN_COURS;
        this.dateDebut = LocalDateTime.now();
        this.evenementPublie = false;
    }

    public Long getId() { return id; }
    public Examen getExamen() { return examen; }
    public Long getEtudiantId() { return etudiantId; }
    public StatutCopie getStatut() { return statut; }
    public LocalDateTime getDateDebut() { return dateDebut; }
    public LocalDateTime getDateRemise() { return dateRemise; }
    public boolean isEvenementPublie() { return evenementPublie; }
    public Long getNoteId() { return noteId; }
    public List<Reponse> getReponses() { return reponses; }

    public void setStatut(StatutCopie statut) { this.statut = statut; }
    public void setDateRemise(LocalDateTime dateRemise) { this.dateRemise = dateRemise; }
    public void setNoteId(Long noteId) { this.noteId = noteId; }
}
