package com.edustream.course.service;

import com.edustream.course.domain.Cours;
import com.edustream.course.dto.CoursRequest;
import com.edustream.course.exception.CodeCoursDejaUtiliseException;
import com.edustream.course.exception.CoursIntrouvableException;
import com.edustream.course.repository.CoursRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CoursService {

    private final CoursRepository repository;

    public CoursService(CoursRepository repository) {
        this.repository = repository;
    }

    /** UC1 — catalogue des cours. */
    @Transactional(readOnly = true)
    public List<Cours> lister() {
        return repository.findAll();
    }

    /** Retourne le cours d'identifiant id, ou lance CoursIntrouvableException. */
    @Transactional(readOnly = true)
    public Cours trouver(Long id) {
        return repository.findById(id).orElseThrow(() -> new CoursIntrouvableException(id));
    }

    /** UC5 — un enseignant publie un cours. Le code du cours est unique. */
    @Transactional
    public Cours creer(CoursRequest requete) {
        if (repository.existsByCode(requete.code())) {
            throw new CodeCoursDejaUtiliseException(requete.code());
        }
        return repository.save(new Cours(requete.code(), requete.titre(), requete.description(),
                requete.enseignantId(), requete.videoUrl()));
    }
}
