package com.archive.backend.controller;

import com.archive.backend.dto.ArchiveDto;
import com.archive.backend.service.ArchiveService;
import org.springframework.data.domain.Page;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/archives")
public class ArchiveController {

    private final ArchiveService service;

    public ArchiveController(ArchiveService service) {
        this.service = service;
    }

    // ✅ pagination backend
    @GetMapping
    public Page<ArchiveDto> getAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size
    ) {
        return service.findAllPaginated(page, size);
    }

    @PostMapping
    public ArchiveDto create(@RequestBody ArchiveDto dto, Authentication authentication) {
        return service.save(dto, authentication.getName());
    }

    @PutMapping("/{id}/retour")
    public ArchiveDto retournerArchive(@PathVariable Long id, Authentication authentication) {
        return service.retournerArchive(id, authentication.getName());
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}