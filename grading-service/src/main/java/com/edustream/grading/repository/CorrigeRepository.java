package com.edustream.grading.repository;

import com.edustream.grading.domain.Corrige;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CorrigeRepository extends JpaRepository<Corrige, Long> {

    List<Corrige> findByExamenIdOrderByQuestionId(Long examenId);

    boolean existsByExamenId(Long examenId);
}
