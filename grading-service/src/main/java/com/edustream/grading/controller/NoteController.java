package com.edustream.grading.controller;

import com.edustream.grading.dto.AjustementRequest;
import com.edustream.grading.dto.HistoriqueResponse;
import com.edustream.grading.dto.NoteResponse;
import com.edustream.grading.dto.PublicationRequest;
import com.edustream.grading.dto.PublicationResponse;
import com.edustream.grading.service.NoteService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/notes")
public class NoteController {

    private final NoteService service;

    public NoteController(NoteService service) {
        this.service = service;
    }

    /** GET /api/notes/etudiants/{etudiantId} : les notes PUBLIÉES de l'étudiant (EF4 : rien avant publication). */
    @GetMapping("/etudiants/{etudiantId}")
    public List<NoteResponse> notesEtudiant(@PathVariable Long etudiantId) {
        return service.notesEtudiant(etudiantId).stream().map(NoteResponse::from).toList();
    }

    /** GET /api/notes/examens/{examenId} : vue enseignant, toutes les notes de l'examen. */
    @GetMapping("/examens/{examenId}")
    public List<NoteResponse> notesExamen(@PathVariable Long examenId) {
        return service.notesExamen(examenId).stream().map(NoteResponse::from).toList();
    }

    /** GET /api/notes/{id} : une note, vue enseignant (404 si absente). */
    @GetMapping("/{id}")
    public NoteResponse trouver(@PathVariable Long id) {
        return NoteResponse.from(service.trouver(id));
    }

    /** GET /api/notes/{id}/historique : toutes les versions de la note (EF5). */
    @GetMapping("/{id}/historique")
    public List<HistoriqueResponse> historique(@PathVariable Long id) {
        return service.historique(id).stream().map(HistoriqueResponse::from).toList();
    }

    /** POST /api/notes/examens/{examenId}/publication : corps {"enseignantId": 1}. Publie les notes corrigées (200). */
    @PostMapping("/examens/{examenId}/publication")
    public PublicationResponse publier(@PathVariable Long examenId, @Valid @RequestBody PublicationRequest requete) {
        return new PublicationResponse(examenId, service.publier(examenId, requete.enseignantId()));
    }

    /**
     * POST /api/notes/{id}/ajustements : corps {"valeur": 15.5, "motif": "...", "enseignantId": 1}.
     * Ajoute une version à l'historique et renvoie la note à jour (200 ; 404 ; 409 si même valeur).
     */
    @PostMapping("/{id}/ajustements")
    public NoteResponse ajuster(@PathVariable Long id, @Valid @RequestBody AjustementRequest requete) {
        return NoteResponse.from(service.ajuster(id, requete.valeur(), requete.motif(), requete.enseignantId()));
    }
}
