package com.edustream.exam.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

/** Prototype : l'identifiant de l'étudiant est passé dans la requête (en production : jeton JWT vérifié par la gateway). */
public record DemarrageRequest(
        @NotNull(message = "l'étudiant est obligatoire")
        @Positive(message = "l'identifiant de l'étudiant doit être positif")
        Long etudiantId) {
}
