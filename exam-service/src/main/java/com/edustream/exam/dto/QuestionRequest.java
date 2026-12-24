package com.edustream.exam.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record QuestionRequest(
        @NotBlank(message = "l'énoncé est obligatoire")
        @Size(max = 500, message = "l'énoncé fait au plus 500 caractères")
        String enonce,

        @NotBlank(message = "les choix sont obligatoires")
        @Pattern(regexp = "[A-Z](,[A-Z]){1,9}", message = "les choix s'écrivent \"A,B,C,D\" (2 à 10 lettres)")
        String choix) {
}
