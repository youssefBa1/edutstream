package com.edustream.grading.service;

import com.edustream.grading.domain.Corrige;
import com.edustream.grading.domain.EvenementTraite;
import com.edustream.grading.domain.HistoriqueNote;
import com.edustream.grading.domain.Note;
import com.edustream.grading.messaging.EvenementPublisher;
import com.edustream.grading.messaging.ExamGraded;
import com.edustream.grading.messaging.ExamSubmitted;
import com.edustream.grading.repository.EvenementTraiteRepository;
import com.edustream.grading.repository.HistoriqueNoteRepository;
import com.edustream.grading.repository.NoteRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Correction automatique d'une copie remise (événement ExamSubmitted). */
@Service
public class CorrectionService {

    private static final Logger log = LoggerFactory.getLogger(CorrectionService.class);
    private static final BigDecimal VINGT = BigDecimal.valueOf(20);

    private final CorrigeService corrigeService;
    private final NoteRepository noteRepository;
    private final HistoriqueNoteRepository historiqueRepository;
    private final EvenementTraiteRepository evenementRepository;
    private final EvenementPublisher publisher;

    public CorrectionService(CorrigeService corrigeService, NoteRepository noteRepository,
                             HistoriqueNoteRepository historiqueRepository,
                             EvenementTraiteRepository evenementRepository, EvenementPublisher publisher) {
        this.corrigeService = corrigeService;
        this.noteRepository = noteRepository;
        this.historiqueRepository = historiqueRepository;
        this.evenementRepository = evenementRepository;
        this.publisher = publisher;
    }

    /**
     * Corrige la copie et crée sa note (statut CORRIGEE, révision 1), puis publie ExamGraded.
     *
     * Traitement IDEMPOTENT :
     *  - eventId déjà dans evenement_traite -> doublon, ignoré (scénario 4)
     *  - note déjà présente pour la copie   -> rien à faire ; la contrainte unique (copie_id) le garantit
     * Examen sans corrigé -> CorrigeIntrouvableException : le message est retenté 3 fois, puis part
     * dans grading.exam-submitted.dlq (scénario 3).
     *
     * Tout est dans UNE transaction : note, historique, eventId traité. ExamGraded est publié avant le
     * commit avec accusé de RabbitMQ ; s'il échoue, tout est annulé et le message ExamSubmitted,
     * non acquitté, sera retraité.
     */
    @Transactional
    public void corriger(ExamSubmitted evenement) {
        String eventId = evenement.eventId().toString();
        if (evenementRepository.existsById(eventId)) {
            log.info("ExamSubmitted {} déjà traité : doublon ignoré", eventId);
            return;
        }
        ExamSubmitted.Payload copie = evenement.payload();
        if (noteRepository.existsByCopieId(copie.copieId())) {
            log.info("La copie {} a déjà une note : rien à faire", copie.copieId());
            evenementRepository.save(new EvenementTraite(eventId, "ExamSubmitted"));
            return;
        }

        List<Corrige> corrige = corrigeService.trouver(copie.examenId());
        BigDecimal valeur = calculerNote(corrige, copie.reponses());

        Note note = noteRepository.save(new Note(copie.copieId(), copie.examenId(), copie.etudiantId(), valeur));
        historiqueRepository.save(new HistoriqueNote(note, null, "Correction automatique", "correction automatique"));
        evenementRepository.save(new EvenementTraite(eventId, "ExamSubmitted"));
        publisher.publier(ExamGraded.de(note));
        log.info("Copie {} corrigée : note {} = {}/20", copie.copieId(), note.getId(), valeur);
    }

    /**
     * Note sur 20 : une question rapporte tous ses points si la réponse est exactement la bonne
     * (même ensemble de lettres), 0 sinon. Une question sans réponse rapporte 0.
     */
    static BigDecimal calculerNote(List<Corrige> corrige, List<ExamSubmitted.ReponseSoumise> reponses) {
        Map<Long, String> parQuestion = reponses == null ? Map.of() : reponses.stream()
                .collect(Collectors.toMap(ExamSubmitted.ReponseSoumise::questionId,
                        r -> CorrigeService.normaliser(r.valeur()), (a, b) -> b));
        BigDecimal total = BigDecimal.ZERO;
        BigDecimal obtenus = BigDecimal.ZERO;
        for (Corrige c : corrige) {
            total = total.add(c.getPoints());
            if (c.getBonneReponse().equals(parQuestion.get(c.getQuestionId()))) {
                obtenus = obtenus.add(c.getPoints());
            }
        }
        return obtenus.multiply(VINGT).divide(total, 2, RoundingMode.HALF_UP);
    }
}
