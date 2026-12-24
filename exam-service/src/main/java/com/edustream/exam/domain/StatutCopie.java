package com.edustream.exam.domain;

import java.util.Set;

/** Cycle de vie d'une copie (dossier, figure 5) : EN_COURS -> SOUMISE -> CORRIGEE. */
public enum StatutCopie {
    EN_COURS, SOUMISE, CORRIGEE;

    /** Les transitions autorisées depuis ce statut. */
    public Set<StatutCopie> transitionsAutorisees() {
        return switch (this) {
            case EN_COURS -> Set.of(SOUMISE);      // remise par l'étudiant ou à l'heure de fin
            case SOUMISE  -> Set.of(CORRIGEE);     // ExamGraded reçu de grading-service
            case CORRIGEE -> Set.of();
        };
    }

    public boolean peutPasserA(StatutCopie cible) {
        return transitionsAutorisees().contains(cible);
    }
}
