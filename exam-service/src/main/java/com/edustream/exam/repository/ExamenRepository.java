package com.edustream.exam.repository;

import com.edustream.exam.domain.Examen;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ExamenRepository extends JpaRepository<Examen, Long> {

    List<Examen> findByCoursId(Long coursId);
}
