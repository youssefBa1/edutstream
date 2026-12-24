package com.edustream.course.dto;

import com.edustream.course.domain.Cours;
import java.time.LocalDateTime;

public record CoursResponse(Long id, String code, String titre, String description,
                            Long enseignantId, String videoUrl, LocalDateTime dateCreation) {
    public static CoursResponse from(Cours c) {
        return new CoursResponse(c.getId(), c.getCode(), c.getTitre(), c.getDescription(),
                c.getEnseignantId(), c.getVideoUrl(), c.getDateCreation());
    }
}
