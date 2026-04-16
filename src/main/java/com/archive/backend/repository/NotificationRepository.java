package com.archive.backend.repository;

import com.archive.backend.model.Notification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NotificationRepository extends JpaRepository<Notification, Long> {

    // ✅ admin/agent : toutes les notifications (récentes d'abord)
    Page<Notification> findAllByOrderByDateNotificationDesc(Pageable pageable);

    // ✅ employe : uniquement ses notifications (récentes d'abord)
    Page<Notification> findByUtilisateurIdOrderByDateNotificationDesc(Long utilisateurId, Pageable pageable);
}