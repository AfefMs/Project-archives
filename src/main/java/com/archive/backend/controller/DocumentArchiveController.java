package com.archive.backend.controller;

import com.archive.backend.dto.DocumentArchiveDto;
import com.archive.backend.service.DocumentArchiveService;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/documents")
public class DocumentArchiveController {

    private final DocumentArchiveService service;

    public DocumentArchiveController(DocumentArchiveService service) {
        this.service = service;
    }

    // upload simple
    @PostMapping(value = "/upload/{archiveId}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public DocumentArchiveDto uploadDocument(
            @PathVariable Long archiveId,
            @RequestParam("file") MultipartFile file
    ) throws IOException {
        return service.uploadDocument(archiveId, file);
    }

    // ✅ upload multiple
    @PostMapping(value = "/upload-multiple/{archiveId}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public List<DocumentArchiveDto> uploadDocuments(
            @PathVariable Long archiveId,
            @RequestParam("files") MultipartFile[] files
    ) throws IOException {
        return service.uploadDocuments(archiveId, files);
    }

    @GetMapping("/archive/{archiveId}")
    public List<DocumentArchiveDto> getDocumentsByArchive(@PathVariable Long archiveId) {
        return service.getDocumentsByArchive(archiveId);
    }

    @GetMapping("/download/{id}")
    public ResponseEntity<Resource> downloadDocument(@PathVariable Long id) {
        Resource resource = service.downloadDocument(id);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + resource.getFilename() + "\"")
                .body(resource);
    }

    @DeleteMapping("/{id}")
    public void deleteDocument(@PathVariable Long id) {
        service.deleteDocument(id);
    }
}