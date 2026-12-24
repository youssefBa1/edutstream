package com.edustream.exam.service;

import com.edustream.exam.domain.Copie;
import com.edustream.exam.domain.Examen;
import com.edustream.exam.domain.Question;
import com.edustream.exam.domain.Reponse;
import com.edustream.exam.domain.StatutCopie;
import com.edustream.exam.exception.CopieDejaRemiseException;
import com.edustream.exam.exception.CopieIntrouvableException;
import com.edustream.exam.exception.CopieNonAutoriseeException;
import com.edustream.exam.exception.EtudiantNonInscritException;
import com.edustream.exam.exception.ExamenFermeException;
import com.edustream.exam.exception.QuestionIntrouvableException;
import com.edustream.exam.exception.ReponseInvalideException;
import com.edustream.exam.repository.CopieRepository;
import com.edustream.exam.repository.InscriptionLocaleRepository;
import com.edustream.exam.repository.QuestionRepository;
import com.edustream.exam.repository.ReponseRepository;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Déroulement d'un examen : ouvrir une copie (UC3), enregistrer les réponses (EF1), remettre (UC4).
 * Ces opérations ne dépendent que d'exam-service et de sa base : aucun autre service n'est appelé.
 */
@Service
public class CopieService {

    /** Une sauvegarde partie juste avant l'heure de fin peut arriver un peu après (dossier, EF2). */
    static final Duration TOLERANCE_RESEAU = Duration.ofMinutes(2);

    private final CopieRepository copieRepository;
    private final QuestionRepository questionRepository;
    private final ReponseRepository reponseRepository;
    private final InscriptionLocaleRepository inscriptionRepository;
    private final ExamenService examenService;

    public CopieService(CopieRepository copieRepository, QuestionRepository questionRepository,
                        ReponseRepository reponseRepository, InscriptionLocaleRepository inscriptionRepository,
                        ExamenService examenService) {
        this.copieRepository = copieRepository;
        this.questionRepository = questionRepository;
        this.reponseRepository = reponseRepository;
        this.inscriptionRepository = inscriptionRepository;
        this.examenService = examenService;
    }

    /**
     * UC3 — l'étudiant ouvre sa copie.
     *  - examen inconnu                     -> ExamenIntrouvableException (404)
     *  - étudiant non inscrit au cours      -> EtudiantNonInscritException (403), vérifié sur la réplique locale
     *  - copie déjà ouverte                 -> on la renvoie : l'étudiant reprend après une coupure (EF3)
     *  - hors de la fenêtre de l'examen     -> ExamenFermeException (409)
     */
    @Transactional
    public Copie demarrer(Long examenId, Long etudiantId) {
        Examen examen = examenService.trouver(examenId);
        if (!inscriptionRepository.existsByCoursIdAndEtudiantId(examen.getCoursId(), etudiantId)) {
            throw new EtudiantNonInscritException(etudiantId, examen.getCoursId());
        }
        Optional<Copie> existante = copieRepository.findByExamenIdAndEtudiantId(examenId, etudiantId);
        if (existante.isPresent()) {
            return existante.get();
        }
        LocalDateTime maintenant = LocalDateTime.now();
        if (maintenant.isBefore(examen.getDateDebut())) {
            throw new ExamenFermeException("L'examen " + examenId + " n'est pas encore ouvert (début : "
                    + examen.getDateDebut() + ")");
        }
        if (maintenant.isAfter(examen.getDateFin())) {
            throw new ExamenFermeException("L'examen " + examenId + " est terminé (fin : " + examen.getDateFin() + ")");
        }
        return copieRepository.save(new Copie(examen, etudiantId));
    }

    /** Consulter sa copie (404 si absente, 403 si elle appartient à un autre étudiant). */
    @Transactional(readOnly = true)
    public Copie trouver(Long copieId, Long etudiantId) {
        Copie copie = copieRepository.findById(copieId).orElseThrow(() -> new CopieIntrouvableException(copieId));
        verifierProprietaire(copie, etudiantId);
        return copie;
    }

    /**
     * EF1 — enregistrer la réponse à une question, dès sa saisie.
     * PUT idempotent : la clé est (copie, question). Renvoyer la même requête donne le même résultat,
     * c'est ce qui permet au navigateur et à la gateway de réessayer sans risque.
     *  - copie inconnue / d'un autre étudiant -> 404 / 403
     *  - copie déjà remise                    -> CopieDejaRemiseException (409)
     *  - après l'heure de fin + tolérance     -> ExamenFermeException (409)
     *  - question d'un autre examen           -> QuestionIntrouvableException (404)
     *  - choix qui n'existe pas               -> ReponseInvalideException (400)
     * La copie est verrouillée le temps de la transaction : une remise simultanée attend la fin de l'écriture.
     */
    @Transactional
    public Reponse enregistrerReponse(Long copieId, Long questionId, Long etudiantId, String valeur) {
        Copie copie = copieRepository.findByIdPourModification(copieId)
                .orElseThrow(() -> new CopieIntrouvableException(copieId));
        verifierProprietaire(copie, etudiantId);
        if (copie.getStatut() != StatutCopie.EN_COURS) {
            throw new CopieDejaRemiseException(copieId);
        }
        Examen examen = copie.getExamen();
        if (LocalDateTime.now().isAfter(examen.getDateFin().plus(TOLERANCE_RESEAU))) {
            throw new ExamenFermeException("L'examen " + examen.getId() + " est terminé : la réponse n'est plus acceptée");
        }
        Question question = questionRepository.findByIdAndExamenId(questionId, examen.getId())
                .orElseThrow(() -> new QuestionIntrouvableException(questionId, examen.getId()));
        String valeurNormalisee = verifierChoix(question, valeur);

        Optional<Reponse> existante = reponseRepository.findByCopieIdAndQuestionId(copieId, questionId);
        if (existante.isPresent()) {
            existante.get().setValeur(valeurNormalisee);      // modification de l'entité : pas besoin de save()
            return existante.get();
        }
        return reponseRepository.save(new Reponse(copie, question, valeurNormalisee));
    }

    /**
     * UC4 — remettre la copie : EN_COURS -> SOUMISE. La copie est ensuite figée (EF3).
     * Idempotent : une copie déjà remise est renvoyée telle quelle (double clic, nouvelle tentative).
     * Phase 3b : publication de ExamSubmitted vers grading-service.
     */
    @Transactional
    public Copie remettre(Long copieId, Long etudiantId) {
        Copie copie = copieRepository.findByIdPourModification(copieId)
                .orElseThrow(() -> new CopieIntrouvableException(copieId));
        verifierProprietaire(copie, etudiantId);
        if (!copie.getStatut().peutPasserA(StatutCopie.SOUMISE)) {
            return copie;                                     // déjà SOUMISE ou CORRIGEE
        }
        copie.setStatut(StatutCopie.SOUMISE);
        copie.setDateRemise(LocalDateTime.now());
        return copie;
    }

    private void verifierProprietaire(Copie copie, Long etudiantId) {
        if (!copie.getEtudiantId().equals(etudiantId)) {
            throw new CopieNonAutoriseeException(copie.getId(), etudiantId);
        }
    }

    /**
     * Vérifie que chaque lettre fait partie des choix de la question, et renvoie la réponse
     * normalisée : majuscules, sans espaces, sans doublon, triée. " c , a " devient "A,C".
     */
    private String verifierChoix(Question question, String valeur) {
        List<String> choisis = Arrays.stream(valeur.toUpperCase().split(","))
                .map(String::trim).filter(lettre -> !lettre.isEmpty()).distinct().sorted().toList();
        List<String> possibles = question.listeChoix();
        if (choisis.isEmpty() || !possibles.containsAll(choisis)) {
            throw new ReponseInvalideException("Réponse \"" + valeur + "\" invalide pour la question "
                    + question.getId() + " : choix possibles " + possibles);
        }
        return String.join(",", choisis);
    }
}
