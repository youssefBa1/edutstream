package com.edustream.exam.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record ReponseRequest(
        @NotNull(message = "l'étudiant est obligatoire")
        @Positive(message = "l'identifiant de l'étudiant doit être positif")
        Long etudiantId,

        @NotBlank(message = "la réponse est obligatoire")
        @Size(max = 50, message = "la réponse fait au plus 50 caractères")
        String valeur) {
}
