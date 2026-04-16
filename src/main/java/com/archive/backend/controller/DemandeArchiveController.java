package com.archive.backend.controller;

import com.archive.backend.dto.DemandeArchiveDto;
import com.archive.backend.service.DemandeArchiveService;
import org.springframework.data.domain.Page;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/demandes")
public class DemandeArchiveController {

    private final DemandeArchiveService service;

    public DemandeArchiveController(DemandeArchiveService service) {
        this.service = service;
    }

    // ✅ EMPLOYE => ses demandes / ADMIN+AGENT => toutes demandes (paginées)
    @GetMapping
    public Page<DemandeArchiveDto> getAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size,
            Authentication authentication
    ) {
        return service.findAllForUser(authentication.getName(), page, size);
    }

    // ✅ EMPLOYE crée (demandeur depuis token)
    @PostMapping
    public DemandeArchiveDto create(@RequestBody DemandeArchiveDto dto, Authentication authentication) {
        return service.save(dto, authentication.getName());
    }

    // ✅ ADMIN/AGENT valide/refuse
    @PutMapping("/{id}/valider")
    public DemandeArchiveDto valider(@PathVariable Long id, Authentication authentication) {
        return service.valider(id, authentication.getName());
    }

    @PutMapping("/{id}/refuser")
    public DemandeArchiveDto refuser(@PathVariable Long id, Authentication authentication) {
        return service.refuser(id, authentication.getName());
    }

    // ✅ ADMIN delete
    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}