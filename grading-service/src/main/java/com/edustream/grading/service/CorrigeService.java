package com.edustream.grading.service;

import com.edustream.grading.domain.Corrige;
import com.edustream.grading.dto.CorrigeQuestionRequest;
import com.edustream.grading.dto.CorrigeRequest;
import com.edustream.grading.exception.CorrigeDejaDeposeException;
import com.edustream.grading.exception.CorrigeIntrouvableException;
import com.edustream.grading.exception.QuestionEnDoubleException;
import com.edustream.grading.repository.CorrigeRepository;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** UC6 — le corrigé d'un examen. Il n'existe que dans grading-service : exam-service ne le voit jamais. */
@Service
public class CorrigeService {

    private final CorrigeRepository repository;

    public CorrigeService(CorrigeRepository repository) {
        this.repository = repository;
    }

    /**
     * Dépose le corrigé d'un examen (une ligne par question).
     *  - corrigé déjà déposé          -> CorrigeDejaDeposeException (409)
     *  - question en double            -> QuestionEnDoubleException (400)
     * Les questions ne sont pas vérifiées auprès d'exam-service : aucun appel synchrone entre services.
     */
    @Transactional
    public List<Corrige> deposer(CorrigeRequest requete) {
        if (repository.existsByExamenId(requete.examenId())) {
            throw new CorrigeDejaDeposeException(requete.examenId());
        }
        Set<Long> vues = new HashSet<>();
        for (CorrigeQuestionRequest q : requete.questions()) {
            if (!vues.add(q.questionId())) {
                throw new QuestionEnDoubleException(q.questionId());
            }
            repository.save(new Corrige(requete.examenId(), q.questionId(), normaliser(q.bonneReponse()),
                    q.points(), requete.enseignantId()));
        }
        return repository.findByExamenIdOrderByQuestionId(requete.examenId());
    }

    /** Le corrigé d'un examen, ou CorrigeIntrouvableException (404). */
    @Transactional(readOnly = true)
    public List<Corrige> trouver(Long examenId) {
        List<Corrige> corrige = repository.findByExamenIdOrderByQuestionId(examenId);
        if (corrige.isEmpty()) {
            throw new CorrigeIntrouvableException(examenId);
        }
        return corrige;
    }

    /** Même règle qu'exam-service : majuscules, sans espaces, sans doublon, triée. " c , a " devient "A,C". */
    static String normaliser(String reponse) {
        if (reponse == null) {
            return "";
        }
        return String.join(",", Arrays.stream(reponse.toUpperCase().split(","))
                .map(String::trim).filter(lettre -> !lettre.isEmpty()).distinct().sorted().toList());
    }
}
