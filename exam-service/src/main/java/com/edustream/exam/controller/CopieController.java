package com.edustream.exam.controller;

import com.edustream.exam.dto.CopieResponse;
import com.edustream.exam.dto.RemiseRequest;
import com.edustream.exam.dto.ReponseRequest;
import com.edustream.exam.dto.ReponseResponse;
import com.edustream.exam.service.CopieService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/copies")
public class CopieController {

    private final CopieService service;

    public CopieController(CopieService service) {
        this.service = service;
    }

    /** GET /api/copies/{id}?etudiantId=1001 : la copie et ses réponses (404 ; 403 si ce n'est pas la sienne). */
    @GetMapping("/{id}")
    public CopieResponse trouver(@PathVariable Long id, @RequestParam Long etudiantId) {
        return CopieResponse.from(service.trouver(id, etudiantId));
    }

    /**
     * PUT /api/copies/{id}/reponses/{questionId} : corps {"etudiantId": 1001, "valeur": "B"}.
     * Idempotent : envoyée deux fois, la requête laisse la même réponse (200).
     * 409 si la copie est remise ou l'examen terminé ; 400 si le choix n'existe pas.
     */
    @PutMapping("/{id}/reponses/{questionId}")
    public ReponseResponse enregistrer(@PathVariable Long id, @PathVariable Long questionId,
                                       @Valid @RequestBody ReponseRequest requete) {
        return ReponseResponse.from(service.enregistrerReponse(id, questionId, requete.etudiantId(), requete.valeur()));
    }

    /** POST /api/copies/{id}/remise : corps {"etudiantId": 1001}. Copie SOUMISE, puis figée (200, idempotent). */
    @PostMapping("/{id}/remise")
    public CopieResponse remettre(@PathVariable Long id, @Valid @RequestBody RemiseRequest requete) {
        return CopieResponse.from(service.remettre(id, requete.etudiantId()));
    }
}
