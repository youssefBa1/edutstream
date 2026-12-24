package com.edustream.exam.domain;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * Copie locale d'une inscription de course-service, reçue par l'événement CourseEnrolled.
 * Sert à vérifier EF2 (« seul un étudiant inscrit compose ») sans appel synchrone à course-service.
 */
@Entity
@Table(name = "inscription_locale")
public class InscriptionLocale {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "inscription_id", nullable = false, unique = true)
    private Long inscriptionId;

    @Column(name = "cours_id", nullable = false)
    private Long coursId;

    @Column(name = "etudiant_id", nullable = false)
    private Long etudiantId;

    @Column(name = "date_reception")
    private LocalDateTime dateReception;

    protected InscriptionLocale() { }       // exigé par JPA

    public InscriptionLocale(Long inscriptionId, Long coursId, Long etudiantId) {
        this.inscriptionId = inscriptionId;
        this.coursId = coursId;
        this.etudiantId = etudiantId;
        this.dateReception = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public Long getInscriptionId() { return inscriptionId; }
    public Long getCoursId() { return coursId; }
    public Long getEtudiantId() { return etudiantId; }
    public LocalDateTime getDateReception() { return dateReception; }
}
