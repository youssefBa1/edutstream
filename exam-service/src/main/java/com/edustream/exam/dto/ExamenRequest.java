package com.edustream.exam.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;
import java.util.List;

public record ExamenRequest(
        @NotNull(message = "le cours est obligatoire")
        Long coursId,

        @NotBlank(message = "le titre est obligatoire")
        @Size(max = 150, message = "le titre fait au plus 150 caractères")
        String titre,

        @NotNull(message = "la date de début est obligatoire")
        LocalDateTime dateDebut,

        @NotNull(message = "la date de fin est obligatoire")
        LocalDateTime dateFin,

        @NotEmpty(message = "il faut au moins une question")
        List<@Valid QuestionRequest> questions) {
}
