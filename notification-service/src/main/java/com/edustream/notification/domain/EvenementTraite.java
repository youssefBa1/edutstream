package com.edustream.notification.domain;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/** Un événement déjà traité : son eventId sert à ignorer les doublons (republication, redélivrance). */
@Entity
@Table(name = "evenement_traite")
public class EvenementTraite {

    @Id
    @Column(name = "event_id", length = 36)
    private String eventId;

    @Column(nullable = false, length = 30)
    private String type;

    @Column(name = "date_traitement", nullable = false)
    private LocalDateTime dateTraitement;

    protected EvenementTraite() { }         // exigé par JPA

    public EvenementTraite(String eventId, String type) {
        this.eventId = eventId;
        this.type = type;
        this.dateTraitement = LocalDateTime.now();
    }

    public String getEventId() { return eventId; }
    public String getType() { return type; }
    public LocalDateTime getDateTraitement() { return dateTraitement; }
}
