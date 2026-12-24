package com.edustream.exam.controller;

import com.edustream.exam.dto.CopieResponse;
import com.edustream.exam.dto.DemarrageRequest;
import com.edustream.exam.dto.ExamenRequest;
import com.edustream.exam.dto.ExamenResponse;
import com.edustream.exam.service.CopieService;
import com.edustream.exam.service.ExamenService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/examens")
public class ExamenController {

    private final ExamenService examenService;
    private final CopieService copieService;

    public ExamenController(ExamenService examenService, CopieService copieService) {
        this.examenService = examenService;
        this.copieService = copieService;
    }

    /** GET /api/examens ou /api/examens?coursId=1 : les examens (sans les bonnes réponses, qu'exam-service ignore). */
    @GetMapping
    public List<ExamenResponse> lister(@RequestParam(required = false) Long coursId) {
        return examenService.lister(coursId).stream().map(ExamenResponse::from).toList();
    }

    /** GET /api/examens/{id} : l'examen et ses questions (404 s'il n'existe pas). */
    @GetMapping("/{id}")
    public ExamenResponse trouver(@PathVariable Long id) {
        return ExamenResponse.from(examenService.trouver(id));
    }

    /** POST /api/examens : créer un examen et ses questions (201 ; 400 si invalide). */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ExamenResponse creer(@Valid @RequestBody ExamenRequest requete) {
        return ExamenResponse.from(examenService.creer(requete));
    }

    /**
     * POST /api/examens/{id}/copies : corps {"etudiantId": 1001}.
     * Ouvre la copie de l'étudiant, ou la renvoie s'il l'a déjà ouverte (reprise après coupure) : 200.
     * 403 si l'étudiant n'est pas inscrit au cours ; 409 hors de la fenêtre de l'examen.
     */
    @PostMapping("/{id}/copies")
    public CopieResponse demarrer(@PathVariable Long id, @Valid @RequestBody DemarrageRequest requete) {
        return CopieResponse.from(copieService.demarrer(id, requete.etudiantId()));
    }
}
