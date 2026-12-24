package com.edustream.exam.service;

import com.edustream.exam.domain.Examen;
import com.edustream.exam.dto.ExamenRequest;
import com.edustream.exam.dto.QuestionRequest;
import com.edustream.exam.exception.DatesExamenInvalidesException;
import com.edustream.exam.exception.ExamenIntrouvableException;
import com.edustream.exam.repository.ExamenRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ExamenService {

    private final ExamenRepository repository;

    public ExamenService(ExamenRepository repository) {
        this.repository = repository;
    }

    /** Les examens, tous ou ceux d'un cours. */
    @Transactional(readOnly = true)
    public List<Examen> lister(Long coursId) {
        return coursId == null ? repository.findAll() : repository.findByCoursId(coursId);
    }

    /** Retourne l'examen d'identifiant id, ou lance ExamenIntrouvableException. */
    @Transactional(readOnly = true)
    public Examen trouver(Long id) {
        return repository.findById(id).orElseThrow(() -> new ExamenIntrouvableException(id));
    }

    /**
     * UC6 — un enseignant crée un examen et ses questions.
     * Le corrigé (les bonnes réponses) est déposé à part dans grading-service : exam-service ne le voit jamais.
     * Le cours n'est pas vérifié auprès de course-service : aucun appel synchrone entre services.
     */
    @Transactional
    public Examen creer(ExamenRequest requete) {
        if (!requete.dateFin().isAfter(requete.dateDebut())) {
            throw new DatesExamenInvalidesException();
        }
        Examen examen = new Examen(requete.coursId(), requete.titre(), requete.dateDebut(), requete.dateFin());
        for (QuestionRequest q : requete.questions()) {
            examen.ajouterQuestion(q.enonce(), q.choix());
        }
        return repository.save(examen);
    }
}
