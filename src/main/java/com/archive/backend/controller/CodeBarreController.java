package com.archive.backend.controller;

import com.archive.backend.dto.CodeBarreDto;
import com.archive.backend.model.CodeBarre;
import com.archive.backend.service.CodeBarreService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/codebarres")
public class CodeBarreController {

    private final CodeBarreService service;

    public CodeBarreController(CodeBarreService service) {
        this.service = service;
    }

    @GetMapping("/{valeur}")
    public ResponseEntity<CodeBarreDto> getByValeur(@PathVariable String valeur) {
        return service.findByValeur(valeur)
                .map(this::convertToDto)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    // Optionnel (garde votre logique actuelle) : POST renvoie aussi DTO
    @PostMapping
    public CodeBarreDto create(@RequestBody CodeBarre code) {
        CodeBarre saved = service.save(code);
        return convertToDto(saved);
    }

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