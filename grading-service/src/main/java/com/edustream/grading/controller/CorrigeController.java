package com.edustream.grading.controller;

import com.edustream.grading.dto.CorrigeRequest;
import com.edustream.grading.dto.CorrigeResponse;
import com.edustream.grading.service.CorrigeService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/corriges")
public class CorrigeController {

    private final CorrigeService service;

    public CorrigeController(CorrigeService service) {
        this.service = service;
    }

    /** POST /api/corriges : déposer le corrigé d'un examen (201 ; 400 si invalide ; 409 s'il existe déjà). */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CorrigeResponse deposer(@Valid @RequestBody CorrigeRequest requete) {
        return CorrigeResponse.from(requete.examenId(), service.deposer(requete));
    }

    /** GET /api/corriges/examens/{examenId} : vue enseignant (404 si aucun corrigé). */
    @GetMapping("/examens/{examenId}")
    public CorrigeResponse trouver(@PathVariable Long examenId) {
        return CorrigeResponse.from(examenId, service.trouver(examenId));
    }
}
