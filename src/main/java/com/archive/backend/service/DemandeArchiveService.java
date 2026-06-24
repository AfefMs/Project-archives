package com.archive.backend.service;

import com.archive.backend.dto.DemandeArchiveDto;
import com.archive.backend.model.Archive;
import com.archive.backend.model.DemandeArchive;
import com.archive.backend.model.MouvementArchive;
import com.archive.backend.model.Utilisateur;
import com.archive.backend.repository.ArchiveRepository;
import com.archive.backend.repository.DemandeArchiveRepository;
import com.archive.backend.repository.MouvementArchiveRepository;
import com.archive.backend.repository.UtilisateurRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;

@Service
public class DemandeArchiveService {

    private final DemandeArchiveRepository repository;
    private final ArchiveRepository archiveRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final NotificationService notificationService;
    private final MouvementArchiveRepository mouvementArchiveRepository;

    public DemandeArchiveService(
            DemandeArchiveRepository repository,
            ArchiveRepository archiveRepository,
            UtilisateurRepository utilisateurRepository,
            NotificationService notificationService,
            MouvementArchiveRepository mouvementArchiveRepository) {

        this.repository = repository;
        this.archiveRepository = archiveRepository;
        this.utilisateurRepository = utilisateurRepository;
        this.notificationService = notificationService;
        this.mouvementArchiveRepository = mouvementArchiveRepository;
    }

    // ✅ Pagination selon rôle
    public Page<DemandeArchiveDto> findAllForUser(String userEmail, int page, int size) {

        Pageable pageable = PageRequest.of(page, size);

        Utilisateur current = utilisateurRepository.findByEmailIgnoreCase(userEmail)
                .orElseThrow(() -> new RuntimeException("Utilisateur introuvable"));

        String role = current.getRole().getLibelle();

        Page<DemandeArchive> demandes;

        if ("EMPLOYE".equalsIgnoreCase(role)) {
            demandes = repository
                    .findByDemandeur_EmailIgnoreCaseOrderByDateDemandeDesc(userEmail, pageable);
        } else {
            demandes = repository.findAllByOrderByDateDemandeDesc(pageable);
        }

        return demandes.map(this::convertToDto);
    }

    // ✅ Création demande (EMPLOYE)
    @Transactional
    public DemandeArchiveDto save(DemandeArchiveDto dto, String demandeurEmail) {

        Utilisateur demandeur = utilisateurRepository.findByEmailIgnoreCase(demandeurEmail)
                .orElseThrow(() -> new RuntimeException("Utilisateur introuvable"));

        Archive archive = archiveRepository.findById(dto.getArchiveId())
                .orElseThrow(() -> new RuntimeException("Archive non trouvée"));

        if (archive.getDisponible() != null && !archive.getDisponible()) {
            throw new RuntimeException("Archive indisponible.");
        }

        if (dto.getDescription() == null || dto.getDescription().trim().length() < 5) {
            throw new RuntimeException("Veuillez préciser la description de la demande.");
        }

        DemandeArchive demande = new DemandeArchive();
        demande.setDateDemande(new Date());
        demande.setStatut("EN_ATTENTE");
        demande.setArchive(archive);
        demande.setDemandeur(demandeur);
        demande.setDescription(dto.getDescription());
        demande.setDateRetourPrevue(dto.getDateRetourPrevue());

        DemandeArchive saved = repository.save(demande);

        // ✅ Notification ADMIN + AGENT
        List<Utilisateur> receivers =
                utilisateurRepository.findByRole_LibelleIn(
                        List.of("ADMIN", "AGENT_ARCHIVE")
                );

        for (Utilisateur user : receivers) {
            notificationService.createNotification(
                    "Nouvelle demande d'archive de " +
                            demandeur.getNom() +
                            " (" + archive.getReference() + ")",
                    user
            );
        }

        return convertToDto(saved);
    }

    // ✅ Validation
    @Transactional
    public DemandeArchiveDto valider(Long id, String userEmail) {

        DemandeArchive demande = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Demande non trouvée"));

        if (!"EN_ATTENTE".equals(demande.getStatut())) {
            throw new RuntimeException("Demande déjà traitée");
        }

        Archive archive = demande.getArchive();

        archive.setDisponible(false);
        archiveRepository.save(archive);

        demande.setStatut("VALIDEE");
        DemandeArchive saved = repository.save(demande);

        Utilisateur agent = utilisateurRepository
                .findByEmailIgnoreCase(userEmail)
                .orElse(null);

        MouvementArchive mouvement = new MouvementArchive();
        mouvement.setTypeMouvement("SORTIE");
        mouvement.setDateMouvement(new Date());
        mouvement.setArchive(archive);
        mouvement.setAgent(agent);
        mouvementArchiveRepository.save(mouvement);

        notificationService.createNotification(
                "✅ Votre demande (" +
                        archive.getReference() +
                        ") a été VALIDÉE.",
                demande.getDemandeur()
        );

        return convertToDto(saved);
    }

    // ✅ Refus
    @Transactional
    public DemandeArchiveDto refuser(Long id, String userEmail) {

        DemandeArchive demande = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Demande non trouvée"));

        if (!"EN_ATTENTE".equals(demande.getStatut())) {
            throw new RuntimeException("Demande déjà traitée");
        }

        demande.setStatut("REFUSEE");
        DemandeArchive saved = repository.save(demande);

        notificationService.createNotification(
                "❌ Votre demande (" +
                        demande.getArchive().getReference() +
                        ") a été REFUSÉE.",
                demande.getDemandeur()
        );

        return convertToDto(saved);
    }

    public void delete(Long id) {
        repository.deleteById(id);
    }

    private DemandeArchiveDto convertToDto(DemandeArchive d) {
        DemandeArchiveDto dto = new DemandeArchiveDto();
        dto.setId(d.getId());
        dto.setDateDemande(d.getDateDemande());
        dto.setStatut(d.getStatut());
        dto.setArchiveId(d.getArchive().getId());
        dto.setDemandeurId(d.getDemandeur().getId());
        dto.setDescription(d.getDescription());
        dto.setDateRetourPrevue(d.getDateRetourPrevue());
        return dto;
    }
}