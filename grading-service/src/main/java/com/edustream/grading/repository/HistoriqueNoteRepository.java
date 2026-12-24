package com.edustream.grading.repository;

import com.edustream.grading.domain.HistoriqueNote;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface HistoriqueNoteRepository extends JpaRepository<HistoriqueNote, Long> {

    List<HistoriqueNote> findByNoteIdOrderByRevision(Long noteId);
}
