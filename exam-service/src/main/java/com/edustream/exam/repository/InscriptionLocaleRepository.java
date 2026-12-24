package com.edustream.exam.repository;

import com.edustream.exam.domain.InscriptionLocale;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InscriptionLocaleRepository extends JpaRepository<InscriptionLocale, Long> {

    boolean existsByCoursIdAndEtudiantId(Long coursId, Long etudiantId);

    boolean existsByInscriptionId(Long inscriptionId);
}
