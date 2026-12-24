package com.edustream.notification.controller;

import com.edustream.notification.dto.NotificationResponse;
import com.edustream.notification.service.NotificationService;
import java.util.List;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final NotificationService service;

    public NotificationController(NotificationService service) {
        this.service = service;
    }

    /** GET /api/notifications/etudiants/{etudiantId} : les messages de l'étudiant, le plus récent d'abord. */
    @GetMapping("/etudiants/{etudiantId}")
    public List<NotificationResponse> lister(@PathVariable Long etudiantId) {
        return service.lister(etudiantId).stream().map(NotificationResponse::from).toList();
    }
}
