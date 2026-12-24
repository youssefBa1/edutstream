package com.edustream.exam.service;

import com.edustream.exam.domain.Copie;
import com.edustream.exam.exception.PublicationEvenementException;
import com.edustream.exam.messaging.EvenementPublisher;
import com.edustream.exam.messaging.ExamSubmitted;
import com.edustream.exam.repository.CopieRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;
import org.springframework.transaction.support.TransactionTemplate;

/**
 * Publie ExamSubmitted sans jamais perdre une copie remise (dossier, section 3 : outbox simplifié).
 *
 *  1. La remise est d'abord ENREGISTRÉE : copie SOUMISE, evenement_publie = false, commit.
 *  2. Juste après le commit, on publie ExamSubmitted et on attend l'accusé de RabbitMQ.
 *  3. Accusé reçu : evenement_publie = true.
 *  4. RabbitMQ absent ou pas d'accusé : la copie reste à false, et la tâche planifiée
 *     (TachesPlanifiees) la republie jusqu'à ce que RabbitMQ confirme.
 *
 * L'étudiant n'attend jamais la correction, et la remise réussit même si RabbitMQ est arrêté.
 * Une copie peut être publiée deux fois (accusé perdu) : même eventId, grading-service l'ignore.
 */
@Service
public class PublicationCopieService {

    private static final Logger log = LoggerFactory.getLogger(PublicationCopieService.class);

    private final CopieRepository copieRepository;
    private final EvenementPublisher publisher;
    private final TransactionTemplate nouvelleTransaction;

    public PublicationCopieService(CopieRepository copieRepository, EvenementPublisher publisher,
                                   PlatformTransactionManager transactionManager) {
        this.copieRepository = copieRepository;
        this.publisher = publisher;
        // Après le commit de la remise, la transaction d'origine est terminée : il en faut une nouvelle.
        this.nouvelleTransaction = new TransactionTemplate(transactionManager);
        this.nouvelleTransaction.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
    }

    /** Étape 2 : appelée par Spring une fois la remise COMMITÉE (jamais si elle a échoué). */
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void apresRemise(CopieRemise remise) {
        publier(remise.copieId());
    }

    /** Publie ExamSubmitted pour cette copie. Ne lève pas d'exception : un échec sera rattrapé. */
    public void publier(Long copieId) {
        try {
            ExamSubmitted evenement = nouvelleTransaction.execute(statut -> {
                Copie copie = copieRepository.findById(copieId).orElseThrow();
                return copie.isEvenementPublie() ? null : ExamSubmitted.de(copie);
            });
            if (evenement == null) {
                return;                                       // déjà publiée entre-temps
            }
            publisher.publier(evenement);                     // attend l'accusé, hors transaction
            nouvelleTransaction.executeWithoutResult(statut -> copieRepository.marquerEvenementPublie(copieId));
        } catch (PublicationEvenementException e) {
            log.warn("ExamSubmitted de la copie {} non publié, nouvelle tentative plus tard : {}", copieId, e.getMessage());
        }
    }
}
