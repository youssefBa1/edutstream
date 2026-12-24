package com.edustream.exam.repository;

import com.edustream.exam.domain.Question;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface QuestionRepository extends JpaRepository<Question, Long> {

    /** La question, seulement si elle appartient bien à cet examen. */
    Optional<Question> findByIdAndExamenId(Long id, Long examenId);
}
