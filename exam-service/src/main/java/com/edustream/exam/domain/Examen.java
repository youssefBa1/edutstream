package com.edustream.exam.domain;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "examen")
public class Examen {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "cours_id", nullable = false)
    private Long coursId;                   // cours de course-service : simple identifiant, pas de clé étrangère

    @Column(nullable = false, length = 150)
    private String titre;

    @Column(name = "date_debut", nullable = false)
    private LocalDateTime dateDebut;

    @Column(name = "date_fin", nullable = false)
    private LocalDateTime dateFin;

    @Column(name = "date_creation")
    private LocalDateTime dateCreation;

    @OneToMany(mappedBy = "examen", cascade = CascadeType.PERSIST)
    @OrderBy("numero")
    private List<Question> questions = new ArrayList<>();

    protected Examen() { }                  // exigé par JPA

    public Examen(Long coursId, String titre, LocalDateTime dateDebut, LocalDateTime dateFin) {
        this.coursId = coursId;
        this.titre = titre;
        this.dateDebut = dateDebut;
        this.dateFin = dateFin;
        this.dateCreation = LocalDateTime.now();
    }

    /** Ajoute la question suivante (numérotée 1, 2, 3...). Enregistrée avec l'examen (cascade). */
    public void ajouterQuestion(String enonce, String choix) {
        questions.add(new Question(this, questions.size() + 1, enonce, choix));
    }

    public Long getId() { return id; }
    public Long getCoursId() { return coursId; }
    public String getTitre() { return titre; }
    public LocalDateTime getDateDebut() { return dateDebut; }
    public LocalDateTime getDateFin() { return dateFin; }
    public LocalDateTime getDateCreation() { return dateCreation; }
    public List<Question> getQuestions() { return questions; }
}
