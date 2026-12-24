package com.edustream.course.controller;

import com.edustream.course.dto.InscriptionRequest;
import com.edustream.course.dto.InscriptionResponse;
import com.edustream.course.service.InscriptionService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/cours/{coursId}/inscriptions")
public class InscriptionController {

    private final InscriptionService service;

    public InscriptionController(InscriptionService service) {
        this.service = service;
    }

    /** POST /api/cours/{coursId}/inscriptions : corps {"etudiantId": 1002} (201 ; 404 ; 409 si déjà inscrit). */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public InscriptionResponse inscrire(@PathVariable Long coursId, @Valid @RequestBody InscriptionRequest requete) {
        return InscriptionResponse.from(service.inscrire(coursId, requete.etudiantId()));
    }

    /** GET /api/cours/{coursId}/inscriptions : les inscrits du cours. */
    @GetMapping
    public List<InscriptionResponse> lister(@PathVariable Long coursId) {
        return service.lister(coursId).stream().map(InscriptionResponse::from).toList();
    }
}
