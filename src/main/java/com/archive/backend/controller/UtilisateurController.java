package com.archive.backend.controller;

import com.archive.backend.dto.UtilisateurDto;
import com.archive.backend.service.UtilisateurService;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/utilisateurs")
public class UtilisateurController {

    private final UtilisateurService service;

    public UtilisateurController(UtilisateurService service) {
        this.service = service;
    }

    @GetMapping
    public Page<UtilisateurDto> getAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size
    ) {
        return service.findAll(page, size);
    }

    @PostMapping
    public UtilisateurDto create(@RequestBody UtilisateurDto dto) {
        return service.save(dto);
    }

    @PutMapping("/{id}")
    public UtilisateurDto update(@PathVariable Long id, @RequestBody UtilisateurDto dto) {
        return service.update(id, dto);
    }
}