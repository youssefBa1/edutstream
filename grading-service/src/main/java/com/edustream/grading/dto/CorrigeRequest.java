package com.edustream.grading.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.util.List;

public record CorrigeRequest(
        @NotNull(message = "l'examen est obligatoire")
        Long examenId,

        @NotNull(message = "l'enseignant est obligatoire")
        Long enseignantId,

        @NotEmpty(message = "il faut au moins une question")
        List<@Valid CorrigeQuestionRequest> questions) {
}
