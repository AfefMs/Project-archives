package com.archive.backend.service;

import com.archive.backend.dto.NotificationDto;
import com.archive.backend.model.Notification;
import com.archive.backend.model.Utilisateur;
import com.archive.backend.repository.NotificationRepository;
import com.archive.backend.repository.UtilisateurRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import org.springframework.transaction.annotation.Transactional;
import java.util.Date;

@Service
@Transactional
public class NotificationService {

    private final NotificationRepository repository;
    private final UtilisateurRepository utilisateurRepository;

    public NotificationService(NotificationRepository repository,
                               UtilisateurRepository utilisateurRepository) {
        this.repository = repository;
        this.utilisateurRepository = utilisateurRepository;
    }

    // ✅ EMPLOYE => ses notifs / ADMIN+AGENT => toutes
    public Page<NotificationDto> findAllForUser(String userEmail, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);

        Utilisateur current = utilisateurRepository.findByEmailIgnoreCase(userEmail)
                .orElseThrow(() -> new RuntimeException("Utilisateur introuvable"));

        String role = "EMPLOYE";
        if (current.getRole() != null && current.getRole().getLibelle() != null) {
            role = current.getRole().getLibelle().trim().toUpperCase();
        }

        Page<Notification> notifPage;

        if ("EMPLOYE".equals(role)) {
            notifPage = repository.findByUtilisateurIdOrderByDateNotificationDesc(current.getId(), pageable);
        } else {
            notifPage = repository.findAllByOrderByDateNotificationDesc(pageable);
        }

        return notifPage.map(this::convertToDto);
    }

    public NotificationDto save(NotificationDto dto) {
        Notification notification = new Notification();

        notification.setMessage(dto.getMessage());
        notification.setLu(dto.getLu() != null ? dto.getLu() : false);
        notification.setDateNotification(dto.getDateNotification() != null ? dto.getDateNotification() : new Date());

        Utilisateur utilisateur = null;
        if (dto.getUtilisateurId() != null) {
            utilisateur = utilisateurRepository.findById(dto.getUtilisateurId()).orElse(null);
        }

        notification.setUtilisateur(utilisateur);

        Notification saved = repository.save(notification);
        return convertToDto(saved);
    }

    // ✅ utilisée par DemandeArchiveService
    public void createNotification(String message, Utilisateur utilisateur) {
        Notification notification = new Notification();
        notification.setMessage(message);
        notification.setLu(false);
        notification.setDateNotification(new Date());
        notification.setUtilisateur(utilisateur);
        repository.save(notification);
    }

    public NotificationDto markAsRead(Long id, String userEmail) {
        Notification notification = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Notification non trouvée"));

        // ✅ EMPLOYE : seulement ses notifs
        Utilisateur current = utilisateurRepository.findByEmailIgnoreCase(userEmail)
                .orElseThrow(() -> new RuntimeException("Utilisateur introuvable"));

        String role = "EMPLOYE";
        if (current.getRole() != null && current.getRole().getLibelle() != null) {
            role = current.getRole().getLibelle().trim().toUpperCase();
        }

        if ("EMPLOYE".equals(role)) {
            if (notification.getUtilisateur() == null ||
                    !notification.getUtilisateur().getId().equals(current.getId())) {
                throw new RuntimeException("Accès refusé");
            }
        }

        notification.setLu(true);
        Notification saved = repository.save(notification);
        return convertToDto(saved);
    }

    public void delete(Long id) {
        repository.deleteById(id);
    }

    private NotificationDto convertToDto(Notification notification) {
        NotificationDto dto = new NotificationDto();
        dto.setId(notification.getId());
        dto.setMessage(notification.getMessage());
        dto.setLu(notification.getLu());
        dto.setDateNotification(notification.getDateNotification());
        if (notification.getUtilisateur() != null) {
            dto.setUtilisateurId(notification.getUtilisateur().getId());
        }
        return dto;
    }
}