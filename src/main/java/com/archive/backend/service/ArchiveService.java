package com.archive.backend.service;

import com.archive.backend.dto.ArchiveDto;
import com.archive.backend.model.Archive;
import com.archive.backend.model.CodeBarre;
import com.archive.backend.model.Emplacement;
import com.archive.backend.model.MouvementArchive;
import com.archive.backend.model.TypeArchive;
import com.archive.backend.model.Utilisateur;
import com.archive.backend.repository.ArchiveRepository;
import com.archive.backend.repository.CodeBarreRepository;
import com.archive.backend.repository.DemandeArchiveRepository;
import com.archive.backend.repository.DocumentArchiveRepository;
import com.archive.backend.repository.EmplacementRepository;
import com.archive.backend.repository.MouvementArchiveRepository;
import com.archive.backend.repository.TypeArchiveRepository;
import com.archive.backend.repository.UtilisateurRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ArchiveService {

    private final ArchiveRepository repository;
    private final TypeArchiveRepository typeArchiveRepository;
    private final EmplacementRepository emplacementRepository;
    private final CodeBarreRepository codeBarreRepository;
    private final MouvementArchiveRepository mouvementArchiveRepository;
    private final DocumentArchiveRepository documentArchiveRepository;
    private final DemandeArchiveRepository demandeArchiveRepository;
    private final UtilisateurRepository utilisateurRepository;

    public ArchiveService(
            ArchiveRepository repository,
            TypeArchiveRepository typeArchiveRepository,
            EmplacementRepository emplacementRepository,
            CodeBarreRepository codeBarreRepository,
            MouvementArchiveRepository mouvementArchiveRepository,
            DocumentArchiveRepository documentArchiveRepository,
            DemandeArchiveRepository demandeArchiveRepository,
            UtilisateurRepository utilisateurRepository) {

        this.repository = repository;
        this.typeArchiveRepository = typeArchiveRepository;
        this.emplacementRepository = emplacementRepository;
        this.codeBarreRepository = codeBarreRepository;
        this.mouvementArchiveRepository = mouvementArchiveRepository;
        this.documentArchiveRepository = documentArchiveRepository;
        this.demandeArchiveRepository = demandeArchiveRepository;
        this.utilisateurRepository = utilisateurRepository;
    }

    // Convert Entity -> DTO
    private ArchiveDto convertToDto(Archive archive) {
        ArchiveDto dto = new ArchiveDto();

        dto.setId(archive.getId());
        dto.setReference(archive.getReference());
        dto.setTitre(archive.getTitre());
        dto.setDescription(archive.getDescription());
        dto.setDisponible(archive.getDisponible());

        if (archive.getTypeArchive() != null) {
            dto.setTypeArchiveId(archive.getTypeArchive().getId());
        }

        if (archive.getEmplacement() != null) {
            dto.setEmplacementId(archive.getEmplacement().getId());
        }

        if (archive.getCodeBarre() != null) {
            dto.setCodeBarreValeur(archive.getCodeBarre().getValeur());
        }

        return dto;
    }

    // Convert DTO -> Entity
    private Archive convertToEntity(ArchiveDto dto) {
        Archive archive = new Archive();

        archive.setReference(dto.getReference());
        archive.setTitre(dto.getTitre());
        archive.setDescription(dto.getDescription());
        archive.setDisponible(dto.getDisponible());
        archive.setDateCreation(new Date());

        if (dto.getTypeArchiveId() != null) {
            TypeArchive type = typeArchiveRepository
                    .findById(dto.getTypeArchiveId())
                    .orElse(null);
            archive.setTypeArchive(type);
        }

        if (dto.getEmplacementId() != null) {
            Emplacement emplacement = emplacementRepository
                    .findById(dto.getEmplacementId())
                    .orElse(null);
            archive.setEmplacement(emplacement);
        }

        return archive;
    }

    // Helper pour récupérer l'utilisateur connecté
    private Utilisateur findAgentByEmail(String userEmail) {
        if (userEmail == null || userEmail.isBlank()) {
            return null;
        }

        String normalizedEmail = userEmail.trim().toLowerCase();

        return utilisateurRepository
                .findByEmailIgnoreCase(normalizedEmail)
                .orElse(null);
    }

    // Ancienne méthode si tu veux encore l'utiliser ailleurs
    public List<ArchiveDto> findAll() {
        return repository.findAll()
                .stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    // Nouvelle méthode paginée
    public Page<ArchiveDto> findAllPaginated(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return repository.findAll(pageable).map(this::convertToDto);
    }

    @Transactional
    public ArchiveDto save(ArchiveDto dto, String userEmail) {

        // 1. Sauvegarder l'archive
        Archive archive = convertToEntity(dto);
        Archive saved = repository.save(archive);

        // 2. Date du jour
        Date now = new Date();
        String datePart = new SimpleDateFormat("dd-MM-yyyy").format(now);

        // 3. ID formaté
        String idPart = String.format("%04d", saved.getId());

        // 4. Début et fin de la journée
        Calendar startCal = Calendar.getInstance();
        startCal.setTime(now);
        startCal.set(Calendar.HOUR_OF_DAY, 0);
        startCal.set(Calendar.MINUTE, 0);
        startCal.set(Calendar.SECOND, 0);
        startCal.set(Calendar.MILLISECOND, 0);

        Calendar endCal = Calendar.getInstance();
        endCal.setTime(now);
        endCal.set(Calendar.HOUR_OF_DAY, 23);
        endCal.set(Calendar.MINUTE, 59);
        endCal.set(Calendar.SECOND, 59);
        endCal.set(Calendar.MILLISECOND, 999);

        // 5. Nombre d'archives créées aujourd'hui
        long countToday = repository.countByDateCreationBetween(
                startCal.getTime(),
                endCal.getTime()
        );

        // 6. Compteur du jour formaté
        String orderPart = String.format("%02d", countToday);

        // 7. Génération du code-barres final
        String generatedCode = "ARC-" + datePart + "-" + idPart + "-" + orderPart;

        // 8. Créer le code-barres si absent
        if (saved.getCodeBarre() == null) {
            CodeBarre codeBarre = new CodeBarre();
            codeBarre.setValeur(generatedCode);
            codeBarre.setArchive(saved);

            CodeBarre savedCodeBarre = codeBarreRepository.save(codeBarre);
            saved.setCodeBarre(savedCodeBarre);
        }

        // 9. Récupérer l'utilisateur connecté
        Utilisateur agent = findAgentByEmail(userEmail);

        // 10. Créer automatiquement un mouvement ARCHIVAGE
        MouvementArchive mouvement = new MouvementArchive();
        mouvement.setTypeMouvement("ARCHIVAGE");
        mouvement.setDateMouvement(new Date());
        mouvement.setArchive(saved);
        mouvement.setAgent(agent);

        mouvementArchiveRepository.save(mouvement);

        return convertToDto(saved);
    }

    @Transactional
    public ArchiveDto retournerArchive(Long id, String userEmail) {
        Archive archive = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Archive non trouvée"));

        archive.setDisponible(true);
        Archive saved = repository.save(archive);

        Utilisateur agent = findAgentByEmail(userEmail);

        MouvementArchive mouvement = new MouvementArchive();
        mouvement.setTypeMouvement("RETOUR");
        mouvement.setDateMouvement(new Date());
        mouvement.setArchive(saved);
        mouvement.setAgent(agent);

        mouvementArchiveRepository.save(mouvement);

        return convertToDto(saved);
    }

    @Transactional
    public void delete(Long id) {
        Archive archive = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Archive non trouvée"));

        // supprimer les documents liés
        documentArchiveRepository.deleteByArchiveId(id);

        // supprimer les mouvements liés
        mouvementArchiveRepository.deleteByArchiveId(id);

        // supprimer les demandes liées
        demandeArchiveRepository.deleteByArchiveId(id);

        // supprimer le code-barres lié
        codeBarreRepository.deleteByArchiveId(id);

        // supprimer l'archive
        repository.delete(archive);
    }
}