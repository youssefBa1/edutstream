package com.edustream.exam.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record RemiseRequest(
        @NotNull(message = "l'étudiant est obligatoire")
        @Positive(message = "l'identifiant de l'étudiant doit être positif")
        Long etudiantId) {
}
