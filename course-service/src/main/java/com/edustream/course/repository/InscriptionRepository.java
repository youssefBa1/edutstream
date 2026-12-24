package com.edustream.course.repository;

import com.edustream.course.domain.Inscription;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InscriptionRepository extends JpaRepository<Inscription, Long> {

    boolean existsByCoursIdAndEtudiantId(Long coursId, Long etudiantId);

    List<Inscription> findByCoursId(Long coursId);
}
