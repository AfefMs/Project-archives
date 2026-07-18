package com.archive.backend.service;

import com.archive.backend.dto.NotificationDto;
import com.archive.backend.model.DemandeArchive;
import com.archive.backend.model.Notification;
import com.archive.backend.model.Utilisateur;
import com.archive.backend.repository.DemandeArchiveRepository;
import com.archive.backend.repository.NotificationRepository;
import com.archive.backend.repository.UtilisateurRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional
public class NotificationService {

    private final NotificationRepository repository;
    private final UtilisateurRepository utilisateurRepository;
    private final DemandeArchiveRepository demandeArchiveRepository;  // 🆕 NOUVEAU

    public NotificationService(NotificationRepository repository,
                               UtilisateurRepository utilisateurRepository,
                               DemandeArchiveRepository demandeArchiveRepository) {  // 🆕 NOUVEAU
        this.repository = repository;
        this.utilisateurRepository = utilisateurRepository;
        this.demandeArchiveRepository = demandeArchiveRepository;
    }

    // ═══════════════════════════════════════════════════
    // ✅ MÉTHODES EXISTANTES (INCHANGÉES)
    // ═══════════════════════════════════════════════════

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

    // ═══════════════════════════════════════════════════
    // 🔔 NOUVEAU : SYSTÈME DE NOTIFICATIONS DE RETARD
    // ═══════════════════════════════════════════════════

    /**
     * ⏰ JOB PLANIFIÉ - Vérifie les retards chaque jour à 09h00
     *
     * Cron : "0 0 9 * * *" = tous les jours à 09h00
     *
     * 🧪 POUR TESTER RAPIDEMENT :
     * Remplace @Scheduled(cron = "0 0 9 * * *")
     * Par     @Scheduled(fixedRate = 30000) // toutes les 30 sec
     */
    @Scheduled(cron = "0 0 9 * * *")
    public Map<String, Object> verifierRetardsArchives() {
        System.out.println("═══════════════════════════════════════════════");
        System.out.println("🔍 VÉRIFICATION DES ARCHIVES EN RETARD");
        System.out.println("📅 " + new SimpleDateFormat("dd/MM/yyyy HH:mm:ss").format(new Date()));
        System.out.println("═══════════════════════════════════════════════");

        Map<String, Object> resultat = new HashMap<>();
        int notifsEnvoyees = 0;
        int retardsDetectes = 0;

        try {
            Date aujourdhui = new Date();

            // Récupérer toutes les demandes VALIDEE avec date de retour dépassée
            List<DemandeArchive> demandesEnRetard = demandeArchiveRepository.findAll().stream()
                    .filter(d -> d.getStatut() != null && d.getStatut().equalsIgnoreCase("VALIDEE"))
                    .filter(d -> d.getDateRetourPrevue() != null)
                    .filter(d -> d.getDateRetourPrevue().before(aujourdhui))
                    .collect(Collectors.toList());

            retardsDetectes = demandesEnRetard.size();
            System.out.println("📊 Demandes en retard détectées : " + retardsDetectes);

            if (demandesEnRetard.isEmpty()) {
                System.out.println("✅ Aucun retard détecté aujourd'hui !");
                resultat.put("succes", true);
                resultat.put("message", "Aucun retard détecté");
                resultat.put("retards_detectes", 0);
                resultat.put("notifications_envoyees", 0);
                return resultat;
            }

            // Récupérer tous les admins (via role.libelle)
            List<Utilisateur> admins = utilisateurRepository.findAll().stream()
                    .filter(u -> u.getRole() != null
                            && u.getRole().getLibelle() != null
                            && u.getRole().getLibelle().trim().equalsIgnoreCase("ADMIN"))
                    .collect(Collectors.toList());

            System.out.println("👑 Nombre d'admins à notifier : " + admins.size());

            // Pour chaque demande en retard
            for (DemandeArchive demande : demandesEnRetard) {
                long joursRetard = calculerJoursRetard(demande.getDateRetourPrevue(), aujourdhui);

                String reference = demande.getArchive() != null ? demande.getArchive().getReference() : "N/A";
                String nomEmploye = demande.getDemandeur() != null ? demande.getDemandeur().getNom() : "?";

                System.out.println(String.format(
                        "⚠️ Archive '%s' en retard de %d jour(s) - Empruntée par %s",
                        reference, joursRetard, nomEmploye
                ));

                // 1. Notification à l'EMPLOYÉ (celui qui a emprunté)
                if (demande.getDemandeur() != null) {
                    envoyerNotificationRetardEmploye(demande, joursRetard);
                    notifsEnvoyees++;
                }

                // 2. Notification à TOUS les ADMINS
                for (Utilisateur admin : admins) {
                    envoyerNotificationRetardAdmin(demande, admin, joursRetard);
                    notifsEnvoyees++;
                }
            }

            System.out.println("✅ " + notifsEnvoyees + " notifications envoyées !");
            System.out.println("═══════════════════════════════════════════════");

            resultat.put("succes", true);
            resultat.put("message", "✅ Vérification terminée");
            resultat.put("retards_detectes", retardsDetectes);
            resultat.put("notifications_envoyees", notifsEnvoyees);

        } catch (Exception e) {
            System.err.println("❌ Erreur : " + e.getMessage());
            e.printStackTrace();
            resultat.put("succes", false);
            resultat.put("erreur", e.getMessage());
        }

        return resultat;
    }

    /**
     * 📱 Envoie une notification à l'employé qui a emprunté
     */
    private void envoyerNotificationRetardEmploye(DemandeArchive demande, long joursRetard) {
        try {
            String reference = demande.getArchive() != null ? demande.getArchive().getReference() : "N/A";
            String titre = demande.getArchive() != null ? demande.getArchive().getTitre() : "";
            String dateStr = new SimpleDateFormat("dd/MM/yyyy").format(demande.getDateRetourPrevue());

            // Vérifier qu'on n'a pas déjà envoyé cette notif aujourd'hui
            if (notificationDejaEnvoyeeAujourdhui(demande.getDemandeur().getId(), reference)) {
                System.out.println("  ℹ️ Notif employé déjà envoyée aujourd'hui, on saute");
                return;
            }

            String message = String.format(
                    "⚠️ Rappel : L'archive %s '%s' devait être rendue le %s. " +
                            "Elle est en retard de %d jour(s). Merci de la rendre au plus vite !",
                    reference, titre, dateStr, joursRetard
            );

            // Utilise la méthode existante createNotification !
            createNotification(message, demande.getDemandeur());
            System.out.println("  📱 Notif EMPLOYÉ envoyée à " + demande.getDemandeur().getNom());
        } catch (Exception e) {
            System.err.println("  ❌ Erreur notif employé : " + e.getMessage());
        }
    }

    /**
     * 👑 Envoie une notification à un admin
     */
    private void envoyerNotificationRetardAdmin(DemandeArchive demande, Utilisateur admin, long joursRetard) {
        try {
            String reference = demande.getArchive() != null ? demande.getArchive().getReference() : "N/A";
            String nomEmploye = demande.getDemandeur() != null ? demande.getDemandeur().getNom() : "?";
            String dateStr = new SimpleDateFormat("dd/MM/yyyy").format(demande.getDateRetourPrevue());

            // Vérifier qu'on n'a pas déjà envoyé cette notif à cet admin aujourd'hui
            if (notificationDejaEnvoyeeAujourdhui(admin.getId(), reference)) {
                System.out.println("  ℹ️ Notif admin déjà envoyée aujourd'hui, on saute");
                return;
            }

            String message = String.format(
                    "🚨 Archive en retard : %s empruntée par %s. Retour prévu le %s. Retard : %d jour(s).",
                    reference, nomEmploye, dateStr, joursRetard
            );

            // Utilise la méthode existante createNotification !
            createNotification(message, admin);
            System.out.println("  👑 Notif ADMIN envoyée à " + admin.getNom());
        } catch (Exception e) {
            System.err.println("  ❌ Erreur notif admin : " + e.getMessage());
        }
    }

    /**
     * 📅 Calcule le nombre de jours de retard
     */
    private long calculerJoursRetard(Date dateRetourPrevue, Date aujourdhui) {
        long diffMs = aujourdhui.getTime() - dateRetourPrevue.getTime();
        return diffMs / (24 * 60 * 60 * 1000);
    }

    /**
     * 🔍 Vérifie si une notification similaire a déjà été envoyée aujourd'hui
     * Évite les doublons
     */
    private boolean notificationDejaEnvoyeeAujourdhui(Long utilisateurId, String referenceArchive) {
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        Date debutJour = cal.getTime();

        return repository.findAll().stream()
                .filter(n -> n.getUtilisateur() != null && n.getUtilisateur().getId().equals(utilisateurId))
                .filter(n -> n.getDateNotification() != null && n.getDateNotification().after(debutJour))
                .filter(n -> n.getMessage() != null && n.getMessage().contains(referenceArchive))
                .findAny()
                .isPresent();
    }
}