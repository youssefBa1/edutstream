package com.edustream.grading.dto;

import jakarta.validation.constraints.NotNull;

public record PublicationRequest(
        @NotNull(message = "l'enseignant est obligatoire")
        Long enseignantId) {
}
