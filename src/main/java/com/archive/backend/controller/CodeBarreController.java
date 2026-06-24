package com.archive.backend.controller;

import com.archive.backend.dto.CodeBarreDto;
import com.archive.backend.model.CodeBarre;
import com.archive.backend.service.CodeBarreService;

import com.google.zxing.WriterException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;

@RestController
@RequestMapping("/api/codebarres")
public class CodeBarreController {

    private final CodeBarreService service;

    public CodeBarreController(CodeBarreService service) {
        this.service = service;
    }

    // ============================================================
    // 🔹 Endpoints existants
    // ============================================================

    @GetMapping("/{valeur}")
    public ResponseEntity<CodeBarreDto> getByValeur(@PathVariable String valeur) {
        return service.findByValeur(valeur)
                .map(this::convertToDto)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    public CodeBarreDto create(@RequestBody CodeBarre code) {
        CodeBarre saved = service.save(code);
        return convertToDto(saved);
    }

    // ============================================================
    // 🆕 NOUVEAUX endpoints : génération PNG + PDF
    // ============================================================

    /**
     * Retourne le code-barres au format PNG
     * GET /api/codebarres/{valeur}/image
     */
    @GetMapping("/{valeur}/image")
    public ResponseEntity<byte[]> getBarcodeImage(@PathVariable String valeur) {
        try {
            byte[] image = service.generateBarcodePng(valeur, 400, 80);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.IMAGE_PNG);
            headers.setContentDispositionFormData("inline", valeur + ".png");

            return new ResponseEntity<>(image, headers, 200);
        } catch (WriterException | IOException e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * Retourne l'étiquette PDF imprimable
     * GET /api/codebarres/{valeur}/pdf
     */
    @GetMapping("/{valeur}/pdf")
    public ResponseEntity<byte[]> getLabelPdf(@PathVariable String valeur) {
        try {
            byte[] pdf = service.generateLabelPdf(valeur);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_PDF);
            headers.setContentDispositionFormData("inline", "etiquette-" + valeur + ".pdf");

            return new ResponseEntity<>(pdf, headers, 200);
        } catch (WriterException | IOException e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    // ============================================================
    // 🔹 Helper privé
    // ============================================================

    private CodeBarreDto convertToDto(CodeBarre codeBarre) {
        CodeBarreDto dto = new CodeBarreDto();

        dto.setId(codeBarre.getId());
        dto.setValeur(codeBarre.getValeur());
        dto.setDateGeneration(codeBarre.getDateGeneration());

        if (codeBarre.getArchive() != null) {
            dto.setArchiveId(codeBarre.getArchive().getId());
            dto.setArchiveReference(codeBarre.getArchive().getReference());
            dto.setArchiveTitre(codeBarre.getArchive().getTitre());
        }

        return dto;
    }
}