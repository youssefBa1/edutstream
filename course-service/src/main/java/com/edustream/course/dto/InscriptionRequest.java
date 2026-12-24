package com.edustream.course.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record InscriptionRequest(
        @NotNull(message = "l'étudiant est obligatoire")
        @Positive(message = "l'identifiant de l'étudiant doit être positif")
        Long etudiantId) {
}
