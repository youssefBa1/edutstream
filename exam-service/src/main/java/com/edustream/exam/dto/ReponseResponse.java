package com.edustream.exam.dto;

import com.edustream.exam.domain.Reponse;
import java.time.LocalDateTime;

public record ReponseResponse(Long questionId, String valeur, LocalDateTime dateMaj) {
    public static ReponseResponse from(Reponse r) {
        return new ReponseResponse(r.getQuestion().getId(), r.getValeur(), r.getDateMaj());
    }
}
