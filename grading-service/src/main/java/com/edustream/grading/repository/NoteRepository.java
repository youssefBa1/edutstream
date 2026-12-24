package com.edustream.grading.repository;

import com.edustream.grading.domain.Note;
import com.edustream.grading.domain.StatutNote;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NoteRepository extends JpaRepository<Note, Long> {

    boolean existsByCopieId(Long copieId);

    List<Note> findByExamenIdOrderById(Long examenId);

    List<Note> findByExamenIdAndStatut(Long examenId, StatutNote statut);

    List<Note> findByEtudiantIdAndStatutOrderByDatePublicationDesc(Long etudiantId, StatutNote statut);
}
