package com.edustream.exam.repository;

import com.edustream.exam.domain.Copie;
import jakarta.persistence.LockModeType;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface CopieRepository extends JpaRepository<Copie, Long> {

    Optional<Copie> findByExamenIdAndEtudiantId(Long examenId, Long etudiantId);

    /**
     * Lit la copie en la verrouillant (SELECT ... FOR UPDATE) jusqu'à la fin de la transaction.
     * Une sauvegarde de réponse et la remise de la même copie passent ainsi l'une après l'autre :
     * aucune réponse ne peut être enregistrée après la remise sans figurer dans la copie remise.
     * Le verrou ne porte que sur UNE copie : les 8 000 étudiants ne se gênent pas entre eux.
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select c from Copie c where c.id = :id")
    Optional<Copie> findByIdPourModification(@Param("id") Long id);
}
