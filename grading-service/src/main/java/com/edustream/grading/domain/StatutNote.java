package com.edustream.grading.domain;

import java.util.Set;

/** Cycle de vie d'une note (dossier, figure 5) : CORRIGEE -> PUBLIEE. Un ajustement ne change pas le statut. */
public enum StatutNote {
    CORRIGEE, PUBLIEE;

    /** Les transitions autorisées depuis ce statut. */
    public Set<StatutNote> transitionsAutorisees() {
        return switch (this) {
            case CORRIGEE -> Set.of(PUBLIEE);      // publication par l'enseignant
            case PUBLIEE  -> Set.of();
        };
    }

    public boolean peutPasserA(StatutNote cible) {
        return transitionsAutorisees().contains(cible);
    }
}
