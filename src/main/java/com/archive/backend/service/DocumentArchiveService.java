package com.archive.backend.service;

import com.archive.backend.dto.DocumentArchiveDto;
import com.archive.backend.model.Archive;
import com.archive.backend.model.DocumentArchive;
import com.archive.backend.repository.ArchiveRepository;
import com.archive.backend.repository.DocumentArchiveRepository;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class DocumentArchiveService {

    private final DocumentArchiveRepository documentRepository;
    private final ArchiveRepository archiveRepository;

    private final String uploadDir = "C:/uploads/archives/";

    public DocumentArchiveService(DocumentArchiveRepository documentRepository,
                                  ArchiveRepository archiveRepository) {
        this.documentRepository = documentRepository;
        this.archiveRepository = archiveRepository;
    }

    public DocumentArchiveDto uploadDocument(Long archiveId, MultipartFile file) throws IOException {
        Archive archive = archiveRepository.findById(archiveId)
                .orElseThrow(() -> new RuntimeException("Archive non trouvée"));

        File directory = new File(uploadDir);
        if (!directory.exists()) {
            directory.mkdirs();
        }

        String uniqueFileName = UUID.randomUUID() + "_" + file.getOriginalFilename();
        String filePath = uploadDir + uniqueFileName;

        File destinationFile = new File(filePath);
        file.transferTo(destinationFile);

        DocumentArchive document = new DocumentArchive();
        document.setNomFichier(file.getOriginalFilename());
        document.setTypeFichier(file.getContentType());
        document.setCheminFichier(filePath);
        document.setTaille(file.getSize());
        document.setArchive(archive);

        DocumentArchive saved = documentRepository.save(document);

        return convertToDto(saved);
    }

    // ✅ nouvelle méthode upload multiple
    public List<DocumentArchiveDto> uploadDocuments(Long archiveId, MultipartFile[] files) throws IOException {
        List<DocumentArchiveDto> uploadedDocuments = new ArrayList<>();

        for (MultipartFile file : files) {
            if (file != null && !file.isEmpty()) {
                uploadedDocuments.add(uploadDocument(archiveId, file));
            }
        }

        return uploadedDocuments;
    }

    public List<DocumentArchiveDto> getDocumentsByArchive(Long archiveId) {
        return documentRepository.findByArchiveId(archiveId)
                .stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    public Resource downloadDocument(Long id) {
        DocumentArchive document = documentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Document non trouvé"));

        return new FileSystemResource(document.getCheminFichier());
    }

    public void deleteDocument(Long id) {
        DocumentArchive document = documentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Document non trouvé"));

        File file = new File(document.getCheminFichier());
        if (file.exists()) {
            file.delete();
        }

        documentRepository.deleteById(id);
    }

    private DocumentArchiveDto convertToDto(DocumentArchive document) {
        DocumentArchiveDto dto = new DocumentArchiveDto();
        dto.setId(document.getId());
        dto.setNomFichier(document.getNomFichier());
        dto.setTypeFichier(document.getTypeFichier());
        dto.setCheminFichier(document.getCheminFichier());
        dto.setTaille(document.getTaille());
        return dto;
    }
}