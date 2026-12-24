package com.edustream.grading.service;

import com.edustream.grading.domain.HistoriqueNote;
import com.edustream.grading.domain.Note;
import com.edustream.grading.domain.StatutNote;
import com.edustream.grading.exception.AucuneNoteException;
import com.edustream.grading.exception.NoteInchangeeException;
import com.edustream.grading.exception.NoteIntrouvableException;
import com.edustream.grading.messaging.EvenementPublisher;
import com.edustream.grading.messaging.GradePublished;
import com.edustream.grading.repository.HistoriqueNoteRepository;
import com.edustream.grading.repository.NoteRepository;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** UC7 (corriger et publier) et UC8 (consulter ses notes). */
@Service
public class NoteService {

    private static final Logger log = LoggerFactory.getLogger(NoteService.class);

    private final NoteRepository noteRepository;
    private final HistoriqueNoteRepository historiqueRepository;
    private final EvenementPublisher publisher;

    public NoteService(NoteRepository noteRepository, HistoriqueNoteRepository historiqueRepository,
                       EvenementPublisher publisher) {
        this.noteRepository = noteRepository;
        this.historiqueRepository = historiqueRepository;
        this.publisher = publisher;
    }

    /** Retourne la note d'identifiant id, ou lance NoteIntrouvableException. */
    @Transactional(readOnly = true)
    public Note trouver(Long id) {
        return noteRepository.findById(id).orElseThrow(() -> new NoteIntrouvableException(id));
    }

    /** Vue enseignant : toutes les notes d'un examen, publiées ou non. */
    @Transactional(readOnly = true)
    public List<Note> notesExamen(Long examenId) {
        return noteRepository.findByExamenIdOrderById(examenId);
    }

    /** UC8 / EF4 — vue étudiant : SEULEMENT les notes publiées. */
    @Transactional(readOnly = true)
    public List<Note> notesEtudiant(Long etudiantId) {
        return noteRepository.findByEtudiantIdAndStatutOrderByDatePublicationDesc(etudiantId, StatutNote.PUBLIEE);
    }

    /** EF5 — toutes les versions de la note, de la correction automatique au dernier ajustement. */
    @Transactional(readOnly = true)
    public List<HistoriqueNote> historique(Long noteId) {
        trouver(noteId);
        return historiqueRepository.findByNoteIdOrderByRevision(noteId);
    }

    /**
     * UC7 — l'enseignant publie les notes d'un examen : CORRIGEE -> PUBLIEE, puis un GradePublished par note.
     *  - aucune note pour l'examen -> AucuneNoteException (404)
     *  - notes déjà publiées       -> rien à faire, 0 note publiée (requête rejouable sans effet)
     * Si RabbitMQ ne confirme pas un événement, toute la publication est annulée (503) : aucune note
     * n'est visible sans que l'étudiant en soit informé.
     */
    @Transactional
    public int publier(Long examenId, Long enseignantId) {
        if (noteRepository.findByExamenIdOrderById(examenId).isEmpty()) {
            throw new AucuneNoteException(examenId);
        }
        List<Note> aPublier = noteRepository.findByExamenIdAndStatut(examenId, StatutNote.CORRIGEE);
        for (Note note : aPublier) {
            note.setStatut(StatutNote.PUBLIEE);
            note.setDatePublication(LocalDateTime.now());
            publisher.publier(GradePublished.de(note));
        }
        log.info("Examen {} : {} note(s) publiée(s) par l'enseignant {}", examenId, aPublier.size(), enseignantId);
        return aPublier.size();
    }

    /**
     * UC7 / EF5 — ajuster une note, avant ou après sa publication.
     * La révision augmente et une NOUVELLE ligne est ajoutée à l'historique : rien n'est écrasé.
     * Si la note est déjà publiée, un nouveau GradePublished (révision suivante) informe l'étudiant.
     *  - note inconnue    -> NoteIntrouvableException (404)
     *  - même valeur      -> NoteInchangeeException (409)
     */
    @Transactional
    public Note ajuster(Long noteId, BigDecimal valeur, String motif, Long enseignantId) {
        Note note = trouver(noteId);
        if (note.getValeur().compareTo(valeur) == 0) {
            throw new NoteInchangeeException(noteId, note.getValeur());
        }
        BigDecimal ancienne = note.getValeur();
        note.ajuster(valeur);
        historiqueRepository.save(new HistoriqueNote(note, ancienne, motif, "enseignant " + enseignantId));
        if (note.getStatut() == StatutNote.PUBLIEE) {
            publisher.publier(GradePublished.de(note));
        }
        log.info("Note {} ajustée : {} -> {} (révision {})", noteId, ancienne, valeur, note.getRevision());
        return note;
    }
}
