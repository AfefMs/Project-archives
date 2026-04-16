package com.archive.backend.service;

import com.archive.backend.dto.MouvementArchiveDto;
import com.archive.backend.model.MouvementArchive;
import com.archive.backend.repository.MouvementArchiveRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
public class MouvementArchiveService {

    private final MouvementArchiveRepository repository;

    public MouvementArchiveService(MouvementArchiveRepository repository) {
        this.repository = repository;
    }

    public Page<MouvementArchiveDto> findAll(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return repository.findAll(pageable).map(this::convertToDto);
    }

    // ✅ save + conversion DTO
    public MouvementArchiveDto save(MouvementArchive m) {
        MouvementArchive saved = repository.save(m);
        return convertToDto(saved);
    }

    private MouvementArchiveDto convertToDto(MouvementArchive mouvement) {
        MouvementArchiveDto dto = new MouvementArchiveDto();

        dto.setId(mouvement.getId());
        dto.setTypeMouvement(mouvement.getTypeMouvement());
        dto.setDateMouvement(mouvement.getDateMouvement());

        if (mouvement.getArchive() != null) {
            dto.setArchiveId(mouvement.getArchive().getId());
            dto.setArchiveReference(mouvement.getArchive().getReference());
            dto.setArchiveTitre(mouvement.getArchive().getTitre());
        }

        if (mouvement.getAgent() != null) {
            dto.setAgentId(mouvement.getAgent().getId());
            dto.setAgentNom(mouvement.getAgent().getNom());
        }

        return dto;
    }
}