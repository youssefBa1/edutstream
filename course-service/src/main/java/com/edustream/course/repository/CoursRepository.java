package com.edustream.course.repository;

import com.edustream.course.domain.Cours;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CoursRepository extends JpaRepository<Cours, Long> {

    boolean existsByCode(String code);
}
