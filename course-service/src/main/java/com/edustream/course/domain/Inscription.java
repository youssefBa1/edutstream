package com.edustream.course.domain;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "inscription")
public class Inscription {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cours_id", nullable = false)
    private Cours cours;                    // même base que le cours : la relation JPA est autorisée

    @Column(name = "etudiant_id", nullable = false)
    private Long etudiantId;                // identifiant de l'annuaire de l'université : pas de clé étrangère

    @Column(name = "date_inscription")
    private LocalDateTime dateInscription;

    protected Inscription() { }             // exigé par JPA

    public Inscription(Cours cours, Long etudiantId) {
        this.cours = cours;
        this.etudiantId = etudiantId;
        this.dateInscription = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public Cours getCours() { return cours; }
    public Long getEtudiantId() { return etudiantId; }
    public LocalDateTime getDateInscription() { return dateInscription; }
}
