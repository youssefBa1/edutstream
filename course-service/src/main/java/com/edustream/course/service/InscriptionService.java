package com.edustream.course.service;

import com.edustream.course.domain.Cours;
import com.edustream.course.domain.Inscription;
import com.edustream.course.exception.DejaInscritException;
import com.edustream.course.messaging.CourseEnrolled;
import com.edustream.course.messaging.EvenementPublisher;
import com.edustream.course.repository.InscriptionRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class InscriptionService {

    private final InscriptionRepository repository;
    private final CoursService coursService;
    private final EvenementPublisher publisher;

    public InscriptionService(InscriptionRepository repository, CoursService coursService,
                              EvenementPublisher publisher) {
        this.repository = repository;
        this.coursService = coursService;
        this.publisher = publisher;
    }

    /**
     * UC2 — inscrire un étudiant à un cours.
     *  - cours inconnu          -> CoursIntrouvableException (via coursService.trouver)
     *  - étudiant déjà inscrit  -> DejaInscritException
     *  - RabbitMQ indisponible   -> PublicationEvenementException (503), l'inscription est annulée
     * La contrainte d'unicité (cours_id, etudiant_id) protège aussi contre deux requêtes simultanées.
     *
     * L'événement CourseEnrolled est publié APRÈS l'enregistrement (l'INSERT est déjà exécuté,
     * l'id est connu) mais AVANT le commit : si RabbitMQ ne confirme pas, la transaction est
     * annulée. Il n'existe donc jamais d'inscription sans événement. Le cas inverse (événement
     * confirmé puis échec du commit) est très rare ; exam-service le tolère.
     */
    @Transactional
    public Inscription inscrire(Long coursId, Long etudiantId) {
        Cours cours = coursService.trouver(coursId);
        if (repository.existsByCoursIdAndEtudiantId(coursId, etudiantId)) {
            throw new DejaInscritException(etudiantId, coursId);
        }
        Inscription inscription = repository.save(new Inscription(cours, etudiantId));
        publisher.publier(CourseEnrolled.de(inscription));
        return inscription;
    }

    /** Les inscrits d'un cours (404 si le cours n'existe pas). */
    @Transactional(readOnly = true)
    public List<Inscription> lister(Long coursId) {
        coursService.trouver(coursId);
        return repository.findByCoursId(coursId);
    }
}
