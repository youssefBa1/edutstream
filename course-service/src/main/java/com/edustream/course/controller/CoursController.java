package com.edustream.course.controller;

import com.edustream.course.dto.CoursRequest;
import com.edustream.course.dto.CoursResponse;
import com.edustream.course.service.CoursService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/cours")
public class CoursController {

    private final CoursService service;

    public CoursController(CoursService service) {
        this.service = service;
    }

    /** GET /api/cours : le catalogue. */
    @GetMapping
    public List<CoursResponse> lister() {
        return service.lister().stream().map(CoursResponse::from).toList();
    }

    /** GET /api/cours/{id} : un cours (404 s'il n'existe pas). */
    @GetMapping("/{id}")
    public CoursResponse trouver(@PathVariable Long id) {
        return CoursResponse.from(service.trouver(id));
    }

    /** POST /api/cours : publier un cours (201 ; 400 si invalide ; 409 si le code existe). */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CoursResponse creer(@Valid @RequestBody CoursRequest requete) {
        return CoursResponse.from(service.creer(requete));
    }
}
