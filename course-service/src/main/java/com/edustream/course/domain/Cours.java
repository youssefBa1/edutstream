package com.edustream.course.domain;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "cours")
public class Cours {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 20)
    private String code;

    @Column(nullable = false, length = 150)
    private String titre;

    @Column(length = 1000)
    private String description;

    @Column(name = "enseignant_id", nullable = false)
    private Long enseignantId;              // identifiant de l'annuaire de l'université : pas de clé étrangère

    @Column(name = "video_url")
    private String videoUrl;                // la vidéo est servie par Nginx (HLS) : le service ne garde que l'URL

    @Column(name = "date_creation")
    private LocalDateTime dateCreation;

    protected Cours() { }                   // exigé par JPA

    public Cours(String code, String titre, String description, Long enseignantId, String videoUrl) {
        this.code = code;
        this.titre = titre;
        this.description = description;
        this.enseignantId = enseignantId;
        this.videoUrl = videoUrl;
        this.dateCreation = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public String getCode() { return code; }
    public String getTitre() { return titre; }
    public String getDescription() { return description; }
    public Long getEnseignantId() { return enseignantId; }
    public String getVideoUrl() { return videoUrl; }
    public LocalDateTime getDateCreation() { return dateCreation; }
}
