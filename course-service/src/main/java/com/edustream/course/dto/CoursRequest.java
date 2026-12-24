package com.edustream.course.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CoursRequest(
        @NotBlank(message = "le code est obligatoire")
        @Size(max = 20, message = "le code fait au plus 20 caractères")
        String code,

        @NotBlank(message = "le titre est obligatoire")
        @Size(max = 150, message = "le titre fait au plus 150 caractères")
        String titre,

        @Size(max = 1000, message = "la description fait au plus 1000 caractères")
        String description,

        @NotNull(message = "l'enseignant est obligatoire")
        Long enseignantId,

        @Size(max = 255, message = "l'URL de la vidéo fait au plus 255 caractères")
        String videoUrl) {
}
