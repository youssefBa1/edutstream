package com.edustream.grading.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import java.math.BigDecimal;

public record CorrigeQuestionRequest(
        @NotNull(message = "la question est obligatoire")
        Long questionId,

        @NotBlank(message = "la bonne réponse est obligatoire")
        @Pattern(regexp = "\\s*[A-Za-z](\\s*,\\s*[A-Za-z])*\\s*", message = "la bonne réponse s'écrit \"B\" ou \"A,C\"")
        String bonneReponse,

        @NotNull(message = "les points sont obligatoires")
        @DecimalMin(value = "0.25", message = "une question vaut au moins 0,25 point")
        @DecimalMax(value = "100", message = "une question vaut au plus 100 points")
        BigDecimal points) {
}
