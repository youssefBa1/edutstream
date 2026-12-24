package com.edustream.grading.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public record AjustementRequest(
        @NotNull(message = "la nouvelle valeur est obligatoire")
        @DecimalMin(value = "0", message = "la note est comprise entre 0 et 20")
        @DecimalMax(value = "20", message = "la note est comprise entre 0 et 20")
        @Digits(integer = 2, fraction = 2, message = "au plus deux décimales")
        BigDecimal valeur,

        @NotBlank(message = "le motif est obligatoire (EF5)")
        @Size(max = 255, message = "le motif fait au plus 255 caractères")
        String motif,

        @NotNull(message = "l'enseignant est obligatoire")
        Long enseignantId) {
}
