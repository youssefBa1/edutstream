package com.edustream.notification.repository;

import com.edustream.notification.domain.Notification;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface NotificationRepository extends JpaRepository<Notification, Long> {

    List<Notification> findByEtudiantIdOrderByDateCreationDescIdDesc(Long etudiantId);

    /** La révision la plus récente déjà annoncée pour cette note (vide si aucune). */
    @Query("select max(n.revision) from Notification n where n.noteId = :noteId")
    Optional<Integer> derniereRevision(@Param("noteId") Long noteId);
}
