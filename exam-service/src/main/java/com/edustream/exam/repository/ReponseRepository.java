package com.edustream.exam.repository;

import com.edustream.exam.domain.Reponse;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReponseRepository extends JpaRepository<Reponse, Long> {

    Optional<Reponse> findByCopieIdAndQuestionId(Long copieId, Long questionId);
}
